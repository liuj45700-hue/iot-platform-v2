package com.jiangshan.iotplatform.identity.internal;

import com.jiangshan.iotplatform.audit.AuditCommand;
import com.jiangshan.iotplatform.audit.AuditOperations;
import com.jiangshan.iotplatform.audit.AuditOutcome;
import com.jiangshan.iotplatform.common.BusinessException;
import com.jiangshan.iotplatform.identity.IdentityOperations;
import com.jiangshan.iotplatform.identity.IdentitySecurityProperties;
import com.jiangshan.iotplatform.identity.LoginCommand;
import com.jiangshan.iotplatform.identity.LogoutCommand;
import com.jiangshan.iotplatform.identity.RefreshCommand;
import com.jiangshan.iotplatform.identity.TokenPair;
import com.jiangshan.iotplatform.identity.UserStatus;
import com.jiangshan.iotplatform.tenant.MembershipSnapshot;
import com.jiangshan.iotplatform.tenant.TenantOperations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
class IdentityApplicationService implements IdentityOperations {

    private static final String GENERIC_LOGIN_MESSAGE = "租户、账号或密码不正确";

    private final UserAccountRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TenantOperations tenantOperations;
    private final AuditOperations auditOperations;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiter rateLimiter;
    private final TokenHashingService hashingService;
    private final JwtAccessTokenService accessTokenService;
    private final IdentitySecurityProperties properties;
    private final Clock clock;
    private final TransactionTemplate transactionTemplate;
    private final String dummyPasswordHash;

    IdentityApplicationService(
            UserAccountRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            TenantOperations tenantOperations,
            AuditOperations auditOperations,
            PasswordEncoder passwordEncoder,
            LoginRateLimiter rateLimiter,
            TokenHashingService hashingService,
            JwtAccessTokenService accessTokenService,
            IdentitySecurityProperties properties,
            Clock clock,
            PlatformTransactionManager transactionManager
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tenantOperations = tenantOperations;
        this.auditOperations = auditOperations;
        this.passwordEncoder = passwordEncoder;
        this.rateLimiter = rateLimiter;
        this.hashingService = hashingService;
        this.accessTokenService = accessTokenService;
        this.properties = properties;
        this.clock = clock;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        // 用户不存在时也执行一次 Argon2 校验，减小通过响应时间枚举账号的可能性。
        this.dummyPasswordHash = passwordEncoder.encode("dummy-password-never-used");
    }

    @Override
    @Transactional
    public TokenPair login(LoginCommand command) {
        String tenantSlug = normalizeSlug(command.tenantSlug());
        String email = normalizeEmail(command.email());
        rateLimiter.assertAllowed(tenantSlug, email, command.clientIp());

        UserAccountEntity user = userRepository.findByEmailNormalized(email).orElse(null);
        MembershipSnapshot membership = user == null ? null
                : tenantOperations.findActiveMembership(tenantSlug, user.id()).orElse(null);
        boolean passwordMatches = passwordEncoder.matches(
                command.password(),
                user == null ? dummyPasswordHash : user.passwordHash()
        );

        boolean credentialsValid = user != null
                && user.status() == UserStatus.ACTIVE
                && membership != null
                && passwordMatches;

        if (!credentialsValid) {
            rateLimiter.recordFailure(tenantSlug, email, command.clientIp());
            recordAudit(null, user == null ? null : user.id(), "LOGIN_FAILED", AuditOutcome.FAILURE,
                    email, command.clientIp(), command.traceId(), "invalid credentials or membership");
            // 不区分“用户不存在、密码错误、租户错误”，避免账号枚举。
            throw unauthorized("identity.invalid_credentials", GENERIC_LOGIN_MESSAGE);
        }

        rateLimiter.clear(tenantSlug, email, command.clientIp());
        TokenPair pair = createTokenPair(user, membership, null, UUID.randomUUID(),
                command.clientIp(), command.userAgent());
        recordAudit(membership.tenantId(), user.id(), "LOGIN_SUCCEEDED", AuditOutcome.SUCCESS,
                email, command.clientIp(), command.traceId(), "interactive login");
        return pair;
    }

    @Override
    public TokenPair refresh(RefreshCommand command) {
        RefreshDecision decision = transactionTemplate.execute(status -> rotateRefreshToken(command));
        if (decision == null) {
            throw new IllegalStateException("refresh transaction returned no result");
        }
        if (decision.tokenPair() == null) {
            // 先让吊销事务成功提交，再向客户端返回 401。若在事务内部抛异常，吊销也会回滚。
            throw unauthorized(decision.errorCode(), decision.errorMessage());
        }
        return decision.tokenPair();
    }

    private RefreshDecision rotateRefreshToken(RefreshCommand command) {
        String tokenHash = hashingService.hash(command.refreshToken());
        RefreshTokenEntity current = refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> unauthorized("identity.invalid_refresh_token", "Refresh Token 无效"));
        Instant now = clock.instant();

        // usedAt 表示旧 token 已完成过一次轮换；再次出现就是重放攻击或客户端并发错误。
        if (current.usedAt() != null) {
            refreshTokenRepository.revokeFamily(current.familyId(), now, "REUSE_DETECTED");
            recordAudit(current.tenantId(), current.userId(), "REFRESH_REUSE_DETECTED", AuditOutcome.FAILURE,
                    current.id().toString(), command.clientIp(), command.traceId(), "token family revoked");
            return RefreshDecision.rejected(
                    "identity.refresh_token_reused",
                    "检测到 Refresh Token 重放，会话族已吊销"
            );
        }
        if (current.revokedAt() != null || !now.isBefore(current.expiresAt())) {
            throw unauthorized("identity.invalid_refresh_token", "Refresh Token 已失效");
        }
        if (!current.userAgentHash().equals(hashingService.hash(safeUserAgent(command.userAgent())))) {
            refreshTokenRepository.revokeFamily(current.familyId(), now, "CLIENT_MISMATCH");
            recordAudit(current.tenantId(), current.userId(), "REFRESH_CLIENT_MISMATCH", AuditOutcome.FAILURE,
                    current.id().toString(), command.clientIp(), command.traceId(), "token family revoked");
            return RefreshDecision.rejected(
                    "identity.refresh_client_mismatch",
                    "刷新客户端信息不匹配，会话族已吊销"
            );
        }

        UserAccountEntity user = userRepository.findById(current.userId())
                .filter(item -> item.status() == UserStatus.ACTIVE)
                .orElseThrow(() -> unauthorized("identity.user_inactive", "用户已不可用"));
        MembershipSnapshot membership = tenantOperations
                .findActiveMembership(current.tenantId(), current.userId())
                .orElseThrow(() -> unauthorized("identity.membership_inactive", "成员关系已不可用"));

        current.markUsed(now);
        TokenPair pair = createTokenPair(user, membership, current.id(), current.familyId(),
                command.clientIp(), command.userAgent());
        recordAudit(current.tenantId(), current.userId(), "TOKEN_REFRESHED", AuditOutcome.SUCCESS,
                current.id().toString(), command.clientIp(), command.traceId(), "refresh token rotated");
        return RefreshDecision.accepted(pair);
    }

    @Override
    @Transactional
    public void logout(LogoutCommand command) {
        String tokenHash = hashingService.hash(command.refreshToken());
        refreshTokenRepository.findByTokenHashForUpdate(tokenHash).ifPresent(token -> {
            Instant now = clock.instant();
            refreshTokenRepository.revokeFamily(token.familyId(), now, "LOGOUT");
            recordAudit(token.tenantId(), token.userId(), "LOGOUT", AuditOutcome.SUCCESS,
                    token.id().toString(), command.clientIp(), command.traceId(), "token family revoked");
        });
        // 注销接口始终幂等：不存在的 token 也返回 204，避免泄露 token 是否存在。
    }

    @Override
    @Transactional
    public void ensureDemoUser(UUID userId, String email, String rawPassword) {
        String normalized = normalizeEmail(email);
        if (userRepository.findByEmailNormalized(normalized).isEmpty()) {
            Instant now = clock.instant();
            userRepository.save(new UserAccountEntity(
                    userId,
                    normalized,
                    passwordEncoder.encode(rawPassword),
                    now
            ));
        }
    }

    private TokenPair createTokenPair(
            UserAccountEntity user,
            MembershipSnapshot membership,
            UUID parentTokenId,
            UUID familyId,
            String clientIp,
            String userAgent
    ) {
        Instant issuedAt = clock.instant();
        Instant refreshExpiresAt = issuedAt.plus(properties.refreshTokenTtl());
        String rawRefreshToken = hashingService.newRefreshToken();

        refreshTokenRepository.save(new RefreshTokenEntity(
                UUID.randomUUID(),
                familyId,
                parentTokenId,
                hashingService.hash(rawRefreshToken),
                user.id(),
                membership.tenantId(),
                membership.membershipId(),
                issuedAt,
                refreshExpiresAt,
                clientIp,
                hashingService.hash(safeUserAgent(userAgent))
        ));

        JwtAccessTokenService.IssuedAccessToken access = accessTokenService.issue(user, membership);
        return new TokenPair(
                "Bearer",
                access.value(),
                access.expiresAt(),
                rawRefreshToken,
                refreshExpiresAt,
                membership.tenantId(),
                membership.role().name()
        );
    }

    private void recordAudit(
            UUID tenantId,
            UUID userId,
            String eventType,
            AuditOutcome outcome,
            String subject,
            String clientIp,
            String traceId,
            String detail
    ) {
        auditOperations.record(new AuditCommand(
                tenantId, userId, eventType, outcome, subject, clientIp,
                traceId == null || traceId.isBlank() ? "none" : traceId,
                detail, clock.instant()
        ));
    }

    private String normalizeEmail(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private String normalizeSlug(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private String safeUserAgent(String value) {
        return value == null ? "unknown" : value;
    }

    private BusinessException unauthorized(String code, String message) {
        return new BusinessException(HttpStatus.UNAUTHORIZED, code, message);
    }

    private record RefreshDecision(TokenPair tokenPair, String errorCode, String errorMessage) {
        static RefreshDecision accepted(TokenPair pair) {
            return new RefreshDecision(pair, null, null);
        }

        static RefreshDecision rejected(String code, String message) {
            return new RefreshDecision(null, code, message);
        }
    }
}

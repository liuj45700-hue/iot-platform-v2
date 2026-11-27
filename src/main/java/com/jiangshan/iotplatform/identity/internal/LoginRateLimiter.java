package com.jiangshan.iotplatform.identity.internal;

import com.jiangshan.iotplatform.common.BusinessException;
import com.jiangshan.iotplatform.identity.IdentitySecurityProperties;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.List;

/**
 * Redis 登录失败计数器。
 *
 * <p>键不直接保存邮箱和 IP，而保存它们的摘要。达到阈值后，正确密码也要等窗口结束，
 * 防止攻击者无限尝试。Redis 故障时 fail closed：拒绝登录而不是绕过保护。</p>
 */
@Component
class LoginRateLimiter {

    /**
     * INCR 和首次设置过期时间必须是一个原子操作。否则进程可能恰好在两条命令之间退出，
     * 留下一个永不过期的封禁键。Lua 脚本由 Redis 在单线程中一次执行完。
     */
    private static final DefaultRedisScript<Long> RECORD_FAILURE_SCRIPT = new DefaultRedisScript<>("""
            local attempts = redis.call('INCR', KEYS[1])
            if attempts == 1 then
                redis.call('PEXPIRE', KEYS[1], ARGV[1])
            end
            return attempts
            """, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final IdentitySecurityProperties properties;
    private final TokenHashingService hashingService;

    LoginRateLimiter(
            StringRedisTemplate redisTemplate,
            IdentitySecurityProperties properties,
            TokenHashingService hashingService
    ) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
        this.hashingService = hashingService;
    }

    void assertAllowed(String tenantSlug, String email, String clientIp) {
        try {
            String value = redisTemplate.opsForValue().get(key(tenantSlug, email, clientIp));
            int attempts = value == null ? 0 : Integer.parseInt(value);
            if (attempts >= properties.loginRateLimit().maxAttempts()) {
                throw new BusinessException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "identity.login_rate_limited",
                        "登录失败次数过多，请稍后再试"
                );
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (DataAccessException | NumberFormatException exception) {
            throw unavailable();
        }
    }

    void recordFailure(String tenantSlug, String email, String clientIp) {
        String key = key(tenantSlug, email, clientIp);
        try {
            Long attempts = redisTemplate.execute(
                    RECORD_FAILURE_SCRIPT,
                    List.of(key),
                    Long.toString(properties.loginRateLimit().window().toMillis())
            );
            if (attempts == null) {
                throw unavailable();
            }
            // assertAllowed 负责正常的“第 6 次在密码校验前拒绝”；这里再做一次检查，
            // 可避免多个并发失败请求同时通过前置检查后全部返回 401。
            if (attempts > properties.loginRateLimit().maxAttempts()) {
                throw rateLimited();
            }
        } catch (BusinessException exception) {
            throw exception;
        } catch (DataAccessException exception) {
            throw unavailable();
        }
    }

    void clear(String tenantSlug, String email, String clientIp) {
        try {
            redisTemplate.delete(key(tenantSlug, email, clientIp));
        } catch (DataAccessException exception) {
            throw unavailable();
        }
    }

    private String key(String tenantSlug, String email, String clientIp) {
        String normalized = tenantSlug.strip().toLowerCase(Locale.ROOT)
                + "|" + email.strip().toLowerCase(Locale.ROOT)
                + "|" + clientIp;
        return "iot:v2:login-fail:" + hashingService.hash(normalized);
    }

    private BusinessException unavailable() {
        return new BusinessException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "identity.rate_limiter_unavailable",
                "登录保护服务暂时不可用，请稍后再试"
        );
    }

    private BusinessException rateLimited() {
        return new BusinessException(
                HttpStatus.TOO_MANY_REQUESTS,
                "identity.login_rate_limited",
                "登录失败次数过多，请稍后再试"
        );
    }
}

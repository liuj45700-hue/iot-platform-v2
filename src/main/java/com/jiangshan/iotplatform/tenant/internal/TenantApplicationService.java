package com.jiangshan.iotplatform.tenant.internal;

import com.jiangshan.iotplatform.common.BusinessException;
import com.jiangshan.iotplatform.tenant.MembershipSnapshot;
import com.jiangshan.iotplatform.tenant.MembershipStatus;
import com.jiangshan.iotplatform.tenant.MembershipView;
import com.jiangshan.iotplatform.tenant.TenantOperations;
import com.jiangshan.iotplatform.tenant.TenantRole;
import com.jiangshan.iotplatform.tenant.TenantSnapshot;
import com.jiangshan.iotplatform.tenant.TenantStatus;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class TenantApplicationService implements TenantOperations {

    private final TenantRepository tenantRepository;
    private final MembershipRepository membershipRepository;
    private final Clock clock;

    TenantApplicationService(
            TenantRepository tenantRepository,
            MembershipRepository membershipRepository,
            Clock clock
    ) {
        this.tenantRepository = tenantRepository;
        this.membershipRepository = membershipRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MembershipSnapshot> findActiveMembership(String tenantSlug, UUID userId) {
        return tenantRepository.findBySlugAndStatus(tenantSlug, TenantStatus.ACTIVE)
                .flatMap(tenant -> findActiveMembership(tenant.id(), userId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MembershipSnapshot> findActiveMembership(UUID tenantId, UUID userId) {
        Optional<TenantEntity> tenant = tenantRepository.findById(tenantId)
                .filter(item -> item.status() == TenantStatus.ACTIVE);
        if (tenant.isEmpty()) {
            return Optional.empty();
        }
        return membershipRepository.findByTenantIdAndUserIdAndStatus(
                        tenantId,
                        userId,
                        MembershipStatus.ACTIVE
                )
                .map(membership -> toSnapshot(tenant.get(), membership));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("@tenantAuthorization.isTenantAdmin(authentication, #tenantId)")
    public List<MembershipView> listMemberships(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new BusinessException(
                    HttpStatus.NOT_FOUND,
                    "tenant.not_found",
                    "租户不存在"
            );
        }
        return membershipRepository.findAllByTenantIdOrderByCreatedAtAsc(tenantId).stream()
                .map(item -> new MembershipView(
                        item.id(), item.userId(), item.role(), item.status(), item.createdAt()
                ))
                .toList();
    }

    @Override
    @Transactional
    public TenantSnapshot ensureTenant(UUID tenantId, String slug, String displayName) {
        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseGet(() -> tenantRepository.save(
                        new TenantEntity(tenantId, slug, displayName, clock.instant())
                ));
        return new TenantSnapshot(tenant.id(), tenant.slug(), tenant.displayName(), tenant.status());
    }

    @Override
    @Transactional
    public MembershipSnapshot ensureMembership(
            UUID membershipId,
            UUID tenantId,
            UUID userId,
            TenantRole role
    ) {
        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalStateException("tenant must exist before membership"));
        MembershipEntity membership = membershipRepository
                .findByTenantIdAndUserIdAndStatus(tenantId, userId, MembershipStatus.ACTIVE)
                .orElseGet(() -> membershipRepository.save(
                        new MembershipEntity(membershipId, tenantId, userId, role, Instant.now(clock))
                ));
        return toSnapshot(tenant, membership);
    }

    private MembershipSnapshot toSnapshot(TenantEntity tenant, MembershipEntity membership) {
        return new MembershipSnapshot(
                membership.id(),
                tenant.id(),
                tenant.slug(),
                membership.userId(),
                membership.role(),
                membership.status()
        );
    }
}

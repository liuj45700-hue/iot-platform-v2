package com.jiangshan.iotplatform.tenant.internal;

import com.jiangshan.iotplatform.tenant.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface MembershipRepository extends JpaRepository<MembershipEntity, UUID> {

    Optional<MembershipEntity> findByTenantIdAndUserIdAndStatus(
            UUID tenantId,
            UUID userId,
            MembershipStatus status
    );

    List<MembershipEntity> findAllByTenantIdOrderByCreatedAtAsc(UUID tenantId);
}

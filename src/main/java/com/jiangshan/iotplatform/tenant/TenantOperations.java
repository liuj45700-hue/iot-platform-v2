package com.jiangshan.iotplatform.tenant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** tenant 模块对外公开的应用端口。 */
public interface TenantOperations {

    Optional<MembershipSnapshot> findActiveMembership(String tenantSlug, UUID userId);

    Optional<MembershipSnapshot> findActiveMembership(UUID tenantId, UUID userId);

    List<MembershipView> listMemberships(UUID tenantId);

    TenantSnapshot ensureTenant(UUID tenantId, String slug, String displayName);

    MembershipSnapshot ensureMembership(
            UUID membershipId,
            UUID tenantId,
            UUID userId,
            TenantRole role
    );
}

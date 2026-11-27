package com.jiangshan.iotplatform.tenant;

import java.util.UUID;

/** 身份模块登录与刷新时所需的最小成员关系视图。 */
public record MembershipSnapshot(
        UUID membershipId,
        UUID tenantId,
        String tenantSlug,
        UUID userId,
        TenantRole role,
        MembershipStatus status
) {
}

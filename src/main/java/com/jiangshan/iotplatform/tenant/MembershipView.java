package com.jiangshan.iotplatform.tenant;

import java.time.Instant;
import java.util.UUID;

/** 管理接口返回的成员关系，不泄露密码等身份模块内部数据。 */
public record MembershipView(
        UUID membershipId,
        UUID userId,
        TenantRole role,
        MembershipStatus status,
        Instant createdAt
) {
}

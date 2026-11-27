package com.jiangshan.iotplatform.tenant;

import java.util.UUID;

public record TenantSnapshot(UUID tenantId, String slug, String displayName, TenantStatus status) {
}

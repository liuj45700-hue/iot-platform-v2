package com.jiangshan.iotplatform.tenant;

/**
 * 租户内角色。角色表达职责集合，而不是为每个 URL 临时造一个字符串。
 */
public enum TenantRole {
    TENANT_ADMIN,
    OPERATOR,
    VIEWER
}

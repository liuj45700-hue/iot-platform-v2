package com.jiangshan.iotplatform.tenant.internal;

import com.jiangshan.iotplatform.tenant.MembershipStatus;
import com.jiangshan.iotplatform.tenant.TenantRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

/**
 * 成员关系只保存 UUID，不建立跨模块的 UserAccount JPA 对象引用。
 * 这样 tenant 模块不会在 Java 层依赖 identity 的内部实体。
 */
@Entity
@Table(name = "tenant_membership")
class MembershipEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TenantRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected MembershipEntity() {
    }

    MembershipEntity(UUID id, UUID tenantId, UUID userId, TenantRole role, Instant now) {
        this.id = id;
        this.tenantId = tenantId;
        this.userId = userId;
        this.role = role;
        this.status = MembershipStatus.ACTIVE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    UUID id() {
        return id;
    }

    UUID tenantId() {
        return tenantId;
    }

    UUID userId() {
        return userId;
    }

    TenantRole role() {
        return role;
    }

    MembershipStatus status() {
        return status;
    }

    Instant createdAt() {
        return createdAt;
    }
}

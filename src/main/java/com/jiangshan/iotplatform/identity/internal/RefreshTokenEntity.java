package com.jiangshan.iotplatform.identity.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_token")
class RefreshTokenEntity {

    @Id
    private UUID id;

    @Column(name = "family_id", nullable = false)
    private UUID familyId;

    @Column(name = "parent_token_id")
    private UUID parentTokenId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "membership_id", nullable = false)
    private UUID membershipId;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revoke_reason", length = 80)
    private String revokeReason;

    @Column(name = "created_ip", nullable = false, length = 64)
    private String createdIp;

    @Column(name = "user_agent_hash", nullable = false, length = 64)
    private String userAgentHash;

    @Version
    @Column(nullable = false)
    private long version;

    protected RefreshTokenEntity() {
    }

    RefreshTokenEntity(
            UUID id,
            UUID familyId,
            UUID parentTokenId,
            String tokenHash,
            UUID userId,
            UUID tenantId,
            UUID membershipId,
            Instant issuedAt,
            Instant expiresAt,
            String createdIp,
            String userAgentHash
    ) {
        this.id = id;
        this.familyId = familyId;
        this.parentTokenId = parentTokenId;
        this.tokenHash = tokenHash;
        this.userId = userId;
        this.tenantId = tenantId;
        this.membershipId = membershipId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.createdIp = createdIp;
        this.userAgentHash = userAgentHash;
    }

    UUID id() { return id; }
    UUID familyId() { return familyId; }
    UUID userId() { return userId; }
    UUID tenantId() { return tenantId; }
    UUID membershipId() { return membershipId; }
    Instant expiresAt() { return expiresAt; }
    Instant usedAt() { return usedAt; }
    Instant revokedAt() { return revokedAt; }
    String userAgentHash() { return userAgentHash; }

    void markUsed(Instant now) {
        this.usedAt = now;
    }

    void revoke(Instant now, String reason) {
        if (this.revokedAt == null) {
            this.revokedAt = now;
            this.revokeReason = reason;
        }
    }
}

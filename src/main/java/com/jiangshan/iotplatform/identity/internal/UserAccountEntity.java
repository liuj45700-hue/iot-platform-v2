package com.jiangshan.iotplatform.identity.internal;

import com.jiangshan.iotplatform.identity.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_account")
class UserAccountEntity {

    @Id
    private UUID id;

    @Column(name = "email_normalized", nullable = false, unique = true, length = 254)
    private String emailNormalized;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @Column(name = "password_changed_at", nullable = false)
    private Instant passwordChangedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected UserAccountEntity() {
    }

    UserAccountEntity(UUID id, String emailNormalized, String passwordHash, Instant now) {
        this.id = id;
        this.emailNormalized = emailNormalized;
        this.passwordHash = passwordHash;
        this.status = UserStatus.ACTIVE;
        this.passwordChangedAt = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    UUID id() {
        return id;
    }

    String emailNormalized() {
        return emailNormalized;
    }

    String passwordHash() {
        return passwordHash;
    }

    UserStatus status() {
        return status;
    }
}

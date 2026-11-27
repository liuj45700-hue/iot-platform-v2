-- 第 2 轮：租户、用户、成员关系、Refresh Token 与安全审计。
--
-- 设计原则：
-- 1. ID 由应用生成 UUID，避免依赖数据库自增序列；
-- 2. 用户与成员关系分开，同一个用户未来可以加入多个租户；
-- 3. Refresh Token 只保存 SHA-256 摘要，数据库泄漏时不能直接拿来刷新；
-- 4. used_at + family_id 支持轮换和旧令牌重放检测；
-- 5. Hibernate 只 validate，所有约束和索引必须在迁移中明确声明。

CREATE TABLE tenant (
    id           UUID PRIMARY KEY,
    slug         VARCHAR(63)  NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    version      BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_tenant_slug UNIQUE (slug),
    CONSTRAINT ck_tenant_slug_format CHECK (slug ~ '^[a-z0-9][a-z0-9-]{1,61}[a-z0-9]$'),
    CONSTRAINT ck_tenant_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

CREATE TABLE user_account (
    id                  UUID PRIMARY KEY,
    email_normalized    VARCHAR(254) NOT NULL,
    password_hash       VARCHAR(255) NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    password_changed_at TIMESTAMPTZ  NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL,
    updated_at          TIMESTAMPTZ  NOT NULL,
    version             BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_email UNIQUE (email_normalized),
    CONSTRAINT ck_user_email_lowercase CHECK (email_normalized = lower(email_normalized)),
    CONSTRAINT ck_user_status CHECK (status IN ('ACTIVE', 'LOCKED', 'DISABLED'))
);

CREATE TABLE tenant_membership (
    id         UUID PRIMARY KEY,
    tenant_id  UUID        NOT NULL REFERENCES tenant(id),
    user_id    UUID        NOT NULL REFERENCES user_account(id),
    role       VARCHAR(30) NOT NULL,
    status     VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version    BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_membership_tenant_user UNIQUE (tenant_id, user_id),
    CONSTRAINT ck_membership_role CHECK (role IN ('TENANT_ADMIN', 'OPERATOR', 'VIEWER')),
    CONSTRAINT ck_membership_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

CREATE INDEX idx_membership_user ON tenant_membership(user_id);
CREATE INDEX idx_membership_tenant_status ON tenant_membership(tenant_id, status);

CREATE TABLE refresh_token (
    id              UUID PRIMARY KEY,
    family_id       UUID        NOT NULL,
    parent_token_id UUID        NULL REFERENCES refresh_token(id),
    token_hash      VARCHAR(64) NOT NULL,
    user_id         UUID        NOT NULL REFERENCES user_account(id),
    tenant_id       UUID        NOT NULL REFERENCES tenant(id),
    membership_id   UUID        NOT NULL REFERENCES tenant_membership(id),
    issued_at       TIMESTAMPTZ NOT NULL,
    expires_at      TIMESTAMPTZ NOT NULL,
    used_at         TIMESTAMPTZ NULL,
    revoked_at      TIMESTAMPTZ NULL,
    revoke_reason   VARCHAR(80) NULL,
    created_ip      VARCHAR(64) NOT NULL,
    user_agent_hash VARCHAR(64) NOT NULL,
    version         BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_refresh_expiry CHECK (expires_at > issued_at),
    CONSTRAINT ck_refresh_hash_format CHECK (token_hash ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ck_user_agent_hash_format CHECK (user_agent_hash ~ '^[0-9a-f]{64}$')
);

CREATE INDEX idx_refresh_family ON refresh_token(family_id);
CREATE INDEX idx_refresh_user_active ON refresh_token(user_id, expires_at)
    WHERE revoked_at IS NULL;

CREATE TABLE security_audit_event (
    id           UUID         PRIMARY KEY,
    tenant_id    UUID         NULL,
    actor_user_id UUID        NULL,
    event_type   VARCHAR(80)  NOT NULL,
    outcome      VARCHAR(20)  NOT NULL,
    subject      VARCHAR(254) NOT NULL,
    client_ip    VARCHAR(64)  NOT NULL,
    trace_id     VARCHAR(64)  NOT NULL,
    detail       VARCHAR(500) NOT NULL,
    occurred_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ck_audit_outcome CHECK (outcome IN ('SUCCESS', 'FAILURE'))
);

CREATE INDEX idx_audit_tenant_time ON security_audit_event(tenant_id, occurred_at DESC);
CREATE INDEX idx_audit_actor_time ON security_audit_event(actor_user_id, occurred_at DESC);

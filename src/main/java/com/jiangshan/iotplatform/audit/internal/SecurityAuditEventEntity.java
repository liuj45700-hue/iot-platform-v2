package com.jiangshan.iotplatform.audit.internal;

import com.jiangshan.iotplatform.audit.AuditCommand;
import com.jiangshan.iotplatform.audit.AuditOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** 数据库审计实体只属于 audit 模块内部。 */
@Entity
@Table(name = "security_audit_event")
class SecurityAuditEventEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "actor_user_id")
    private UUID actorUserId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuditOutcome outcome;

    @Column(nullable = false, length = 254)
    private String subject;

    @Column(name = "client_ip", nullable = false, length = 64)
    private String clientIp;

    @Column(name = "trace_id", nullable = false, length = 64)
    private String traceId;

    @Column(nullable = false, length = 500)
    private String detail;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected SecurityAuditEventEntity() {
        // JPA 需要无参构造器。
    }

    static SecurityAuditEventEntity from(AuditCommand command) {
        SecurityAuditEventEntity entity = new SecurityAuditEventEntity();
        entity.id = UUID.randomUUID();
        entity.tenantId = command.tenantId();
        entity.actorUserId = command.actorUserId();
        entity.eventType = requireText(command.eventType(), "eventType", 80);
        entity.outcome = command.outcome();
        entity.subject = requireText(command.subject(), "subject", 254);
        entity.clientIp = requireText(command.clientIp(), "clientIp", 64);
        entity.traceId = requireText(command.traceId(), "traceId", 64);
        entity.detail = requireText(command.detail(), "detail", 500);
        entity.occurredAt = command.occurredAt();
        return entity;
    }

    private static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must contain 1.." + maxLength + " characters");
        }
        return value;
    }
}

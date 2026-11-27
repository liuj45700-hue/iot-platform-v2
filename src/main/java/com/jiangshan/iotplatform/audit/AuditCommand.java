package com.jiangshan.iotplatform.audit;

import java.time.Instant;
import java.util.UUID;

/**
 * 跨模块写入安全审计的稳定命令。
 *
 * <p>tenantId、actorUserId 允许为空，因为登录失败时可能还不能可信地确定用户身份。</p>
 */
public record AuditCommand(
        UUID tenantId,
        UUID actorUserId,
        String eventType,
        AuditOutcome outcome,
        String subject,
        String clientIp,
        String traceId,
        String detail,
        Instant occurredAt
) {
}

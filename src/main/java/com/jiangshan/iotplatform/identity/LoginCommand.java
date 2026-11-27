package com.jiangshan.iotplatform.identity;

public record LoginCommand(
        String tenantSlug,
        String email,
        String password,
        String clientIp,
        String userAgent,
        String traceId
) {
}

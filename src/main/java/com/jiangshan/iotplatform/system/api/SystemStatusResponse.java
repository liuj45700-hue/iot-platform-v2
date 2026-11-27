package com.jiangshan.iotplatform.system.api;

import java.time.Instant;

public record SystemStatusResponse(
        String status,
        String serviceName,
        String apiVersion,
        String instanceId,
        Instant serverTime
) {
}

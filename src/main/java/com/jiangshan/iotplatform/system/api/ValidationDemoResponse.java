package com.jiangshan.iotplatform.system.api;

import java.time.Instant;
import java.util.List;

public record ValidationDemoResponse(
        String message,
        String normalizedDeviceName,
        int sampleIntervalSeconds,
        String alertEmail,
        List<String> tags,
        Instant acceptedAt
) {
}

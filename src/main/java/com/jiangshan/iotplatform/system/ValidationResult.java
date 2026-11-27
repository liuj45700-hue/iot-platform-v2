package com.jiangshan.iotplatform.system;

import java.time.Instant;
import java.util.List;

public record ValidationResult(
        String normalizedDeviceName,
        int sampleIntervalSeconds,
        String alertEmail,
        List<String> tags,
        Instant acceptedAt
) {
}

package com.jiangshan.iotplatform.system;

import java.time.Instant;

/**
 * 模块内部用例的返回值，不直接等同于 HTTP JSON。
 */
public record SystemSnapshot(
        String serviceName,
        String apiVersion,
        String instanceId,
        Instant serverTime
) {
}

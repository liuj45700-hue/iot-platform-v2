package com.jiangshan.iotplatform.identity;

public record RefreshCommand(String refreshToken, String clientIp, String userAgent, String traceId) {
}

package com.jiangshan.iotplatform.identity;

public record LogoutCommand(String refreshToken, String clientIp, String traceId) {
}

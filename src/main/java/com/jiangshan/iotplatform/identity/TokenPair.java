package com.jiangshan.iotplatform.identity;

import java.time.Instant;
import java.util.UUID;

/** Access Token 给 API 使用，Refresh Token 只用于换取下一对令牌。 */
public record TokenPair(
        String tokenType,
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        UUID tenantId,
        String role
) {
}

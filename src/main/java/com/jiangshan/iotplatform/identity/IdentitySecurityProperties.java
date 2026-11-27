package com.jiangshan.iotplatform.identity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.Base64;

/**
 * 身份安全参数集中配置并在启动时校验。
 *
 * <p>HS256 密钥解码后必须至少 32 字节；生产环境漏配时启动失败。</p>
 */
@Validated
@ConfigurationProperties(prefix = "iot.security")
public record IdentitySecurityProperties(
        @NotBlank String issuer,
        @NotBlank String audience,
        @NotBlank String jwtSecretBase64,
        @NotNull Duration accessTokenTtl,
        @NotNull Duration refreshTokenTtl,
        @Valid @NotNull LoginRateLimit loginRateLimit,
        boolean demoDataEnabled
) {
    @AssertTrue(message = "jwt-secret-base64 解码后必须至少 32 字节")
    public boolean isJwtSecretStrongEnough() {
        try {
            return jwtSecretBase64 != null
                    && Base64.getDecoder().decode(jwtSecretBase64).length >= 32;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @AssertTrue(message = "access-token-ttl 必须为正数，且 refresh-token-ttl 必须大于 access-token-ttl")
    public boolean areTokenTtlsValid() {
        return isPositive(accessTokenTtl)
                && isPositive(refreshTokenTtl)
                && refreshTokenTtl.compareTo(accessTokenTtl) > 0;
    }

    private boolean isPositive(Duration value) {
        return value != null && !value.isZero() && !value.isNegative();
    }

    public record LoginRateLimit(@Min(1) int maxAttempts, @NotNull Duration window) {

        @AssertTrue(message = "login-rate-limit.window 必须为正数")
        public boolean isWindowPositive() {
            return window != null && !window.isZero() && !window.isNegative();
        }
    }
}

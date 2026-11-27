package com.jiangshan.iotplatform.common;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 平台自己的配置入口。
 *
 * <p>使用 {@code @ConfigurationProperties} 代替在业务类里散落大量 {@code @Value}。
 * 字段集中、类型明确，并且启动时会做校验。</p>
 */
@Validated
@ConfigurationProperties(prefix = "iot.platform")
public record PlatformProperties(
        @NotBlank String displayName,
        @NotBlank String apiVersion,
        @NotBlank String instanceId
) {
}

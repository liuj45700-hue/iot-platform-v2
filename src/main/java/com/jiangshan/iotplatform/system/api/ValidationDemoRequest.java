package com.jiangshan.iotplatform.system.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 专门用于学习 Bean Validation 的请求 DTO。
 */
public record ValidationDemoRequest(
        @NotBlank(message = "deviceName 不能为空")
        @Size(max = 64, message = "deviceName 最多 64 个字符")
        String deviceName,

        @Min(value = 5, message = "sampleIntervalSeconds 不能小于 5")
        @Max(value = 3600, message = "sampleIntervalSeconds 不能大于 3600")
        int sampleIntervalSeconds,

        @Email(message = "alertEmail 格式不正确")
        @Size(max = 254, message = "alertEmail 最多 254 个字符")
        String alertEmail,

        @Size(max = 10, message = "tags 最多 10 个")
        List<
                @NotBlank(message = "tag 不能为空")
                @Size(max = 32, message = "每个 tag 最多 32 个字符")
                String> tags
) {
    public ValidationDemoRequest {
        // 防止 application service 处理 null，同时复制集合避免调用方事后修改。
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}

package com.jiangshan.iotplatform.system;

import java.util.List;

/**
 * HTTP DTO 转换后的应用层命令。
 *
 * <p>未来即使同一用例被消息队列或定时任务调用，也不需要依赖 Web 注解。</p>
 */
public record ValidationCommand(
        String deviceName,
        int sampleIntervalSeconds,
        String alertEmail,
        List<String> tags
) {
}

package com.jiangshan.iotplatform.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * 统一提供时间来源。
 *
 * <p>业务类不直接调用 Instant.now()，而是注入 Clock。测试时可以换成固定时间，
 * 不需要 sleep，也不会产生偶发失败。</p>
 */
@Configuration(proxyBeanMethods = false)
class TimeConfiguration {

    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }
}

package com.jiangshan.iotplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.modulith.Modulithic;

/**
 * IoT Platform V2 的唯一启动入口。
 *
 * <p>{@link Modulithic} 告诉 Spring Modulith：这是一个模块化单体。以后 identity、device、
 * telemetry 等直接子包都会被识别成业务模块，模块边界由自动化测试持续检查。</p>
 */
@Modulithic(systemName = "IoT Platform V2", sharedModules = "common")
@ConfigurationPropertiesScan
@SpringBootApplication
public class IotPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(IotPlatformApplication.class, args);
    }
}

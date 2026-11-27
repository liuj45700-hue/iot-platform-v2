package com.jiangshan.iotplatform;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * 模块化架构的“护栏测试”。
 *
 * <p>它会检查循环依赖、跨模块访问 internal 包、违反 allowedDependencies 等问题。</p>
 */
class ArchitectureTest {

    @Test
    void applicationModulesMustRespectTheirBoundaries() {
        ApplicationModules.of(IotPlatformApplication.class).verify();
    }
}

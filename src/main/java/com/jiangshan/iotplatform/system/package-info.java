/**
 * 系统信息教学模块。
 *
 * <p>本模块只用于第 1 轮验证工程骨架。它显式声明只允许依赖 common，
 * 后续若有人从这里直接调用 device/telemetry 内部代码，架构测试会失败。</p>
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "System",
        allowedDependencies = "common"
)
package com.jiangshan.iotplatform.system;

/**
 * 用户身份、登录与令牌生命周期模块。
 *
 * <p>identity 依赖 tenant 查询成员关系，依赖 audit 记录安全事件；反向依赖不允许。</p>
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Identity and Session",
        allowedDependencies = {"common", "tenant", "audit"}
)
package com.jiangshan.iotplatform.identity;

/**
 * 租户与成员关系模块。
 *
 * <p>身份模块可以查询某个用户在租户中的成员关系，但不能直接访问本模块 Repository。</p>
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Tenant and Membership",
        allowedDependencies = "common"
)
package com.jiangshan.iotplatform.tenant;

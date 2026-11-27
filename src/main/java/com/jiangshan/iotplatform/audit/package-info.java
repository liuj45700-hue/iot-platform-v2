/**
 * 安全审计模块。
 *
 * <p>其他模块只能通过根包中的 {@code AuditOperations} 写审计事件，不能直接操作审计表。</p>
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Security Audit",
        allowedDependencies = "common"
)
package com.jiangshan.iotplatform.audit;

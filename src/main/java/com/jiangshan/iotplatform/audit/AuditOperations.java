package com.jiangshan.iotplatform.audit;

/** 其他模块唯一可以依赖的审计写入端口。 */
public interface AuditOperations {

    void record(AuditCommand command);
}

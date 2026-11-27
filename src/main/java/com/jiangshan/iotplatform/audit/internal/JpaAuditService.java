package com.jiangshan.iotplatform.audit.internal;

import com.jiangshan.iotplatform.audit.AuditCommand;
import com.jiangshan.iotplatform.audit.AuditOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 使用独立事务保存审计。
 *
 * <p>例如登录失败随后抛出 401，外层事务会回滚；REQUIRES_NEW 确保失败审计仍然落库。</p>
 */
@Service
class JpaAuditService implements AuditOperations {

    private final SecurityAuditEventRepository repository;

    JpaAuditService(SecurityAuditEventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditCommand command) {
        repository.save(SecurityAuditEventEntity.from(command));
    }
}

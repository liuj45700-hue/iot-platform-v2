package com.jiangshan.iotplatform.audit.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface SecurityAuditEventRepository extends JpaRepository<SecurityAuditEventEntity, UUID> {
}

package com.jiangshan.iotplatform.tenant.internal;

import com.jiangshan.iotplatform.tenant.TenantStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface TenantRepository extends JpaRepository<TenantEntity, UUID> {

    Optional<TenantEntity> findBySlugAndStatus(String slug, TenantStatus status);
}

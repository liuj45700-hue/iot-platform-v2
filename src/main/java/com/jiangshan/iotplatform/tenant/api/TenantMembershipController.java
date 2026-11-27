package com.jiangshan.iotplatform.tenant.api;

import com.jiangshan.iotplatform.tenant.MembershipView;
import com.jiangshan.iotplatform.tenant.TenantOperations;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v2/tenants/{tenantId}/memberships")
class TenantMembershipController {

    private final TenantOperations tenantOperations;

    TenantMembershipController(TenantOperations tenantOperations) {
        this.tenantOperations = tenantOperations;
    }

    /** 只有该租户的 TENANT_ADMIN 才能读取成员列表。 */
    @GetMapping
    List<MembershipView> list(@PathVariable UUID tenantId) {
        return tenantOperations.listMemberships(tenantId);
    }
}

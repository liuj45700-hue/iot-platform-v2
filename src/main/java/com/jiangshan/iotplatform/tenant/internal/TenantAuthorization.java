package com.jiangshan.iotplatform.tenant.internal;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 方法级租户守卫：角色正确还不够，JWT 中的 tenant_id 也必须等于资源路径 tenantId。
 */
@Component("tenantAuthorization")
public class TenantAuthorization {

    public boolean isTenantAdmin(Authentication authentication, UUID tenantId) {
        return belongsToTenant(authentication, tenantId)
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_TENANT_ADMIN"));
    }

    private boolean belongsToTenant(Authentication authentication, UUID tenantId) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication) || tenantId == null) {
            return false;
        }
        String tokenTenantId = jwtAuthentication.getToken().getClaimAsString("tenant_id");
        return tenantId.toString().equals(tokenTenantId);
    }
}

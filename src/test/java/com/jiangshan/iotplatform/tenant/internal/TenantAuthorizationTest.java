package com.jiangshan.iotplatform.tenant.internal;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TenantAuthorizationTest {

    private final TenantAuthorization authorization = new TenantAuthorization();

    @Test
    void tenantAdminMustNotAdministerAnotherTenant() {
        UUID alpha = UUID.fromString("10000000-0000-0000-0000-000000000001");
        UUID beta = UUID.fromString("20000000-0000-0000-0000-000000000002");
        Jwt jwt = new Jwt(
                "test-token",
                Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("alg", "none"),
                Map.of("sub", "user-1", "tenant_id", alpha.toString())
        );
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(
                jwt,
                List.of(() -> "ROLE_TENANT_ADMIN")
        );

        assertThat(authorization.isTenantAdmin(authentication, alpha)).isTrue();
        assertThat(authorization.isTenantAdmin(authentication, beta)).isFalse();
    }
}

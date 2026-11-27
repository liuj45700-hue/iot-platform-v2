package com.jiangshan.iotplatform.identity.internal;

import com.jiangshan.iotplatform.identity.IdentitySecurityProperties;
import com.jiangshan.iotplatform.tenant.MembershipSnapshot;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
class JwtAccessTokenService {

    private final JwtEncoder jwtEncoder;
    private final IdentitySecurityProperties properties;
    private final Clock clock;

    JwtAccessTokenService(JwtEncoder jwtEncoder, IdentitySecurityProperties properties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    IssuedAccessToken issue(UserAccountEntity user, MembershipSnapshot membership) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(properties.accessTokenTtl());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .audience(List.of(properties.audience()))
                .issuedAt(issuedAt)
                .notBefore(issuedAt)
                .expiresAt(expiresAt)
                .subject(user.id().toString())
                .id(UUID.randomUUID().toString())
                .claim("tenant_id", membership.tenantId().toString())
                .claim("tenant_slug", membership.tenantSlug())
                .claim("membership_id", membership.membershipId().toString())
                .claim("roles", List.of(membership.role().name()))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedAccessToken(token, expiresAt);
    }

    record IssuedAccessToken(String value, Instant expiresAt) {
    }
}

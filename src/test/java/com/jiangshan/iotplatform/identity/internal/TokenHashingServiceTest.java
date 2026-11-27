package com.jiangshan.iotplatform.identity.internal;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenHashingServiceTest {

    private final TokenHashingService service = new TokenHashingService();

    @Test
    void refreshTokensMustBeRandomAndStoredAsFixedLengthDigest() {
        String first = service.newRefreshToken();
        String second = service.newRefreshToken();

        assertThat(first).isNotEqualTo(second);
        assertThat(first).doesNotContain("+").doesNotContain("/").doesNotEndWith("=");
        assertThat(service.hash(first)).matches("[0-9a-f]{64}");
        assertThat(service.hash(first)).isNotEqualTo(first);
    }
}

package com.jiangshan.iotplatform.identity.internal;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class Argon2PasswordSecurityTest {

    private final PasswordEncoder encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    @Test
    void passwordMustUseArgon2idAndNeverEqualPlaintext() {
        String rawPassword = "Admin-Pass-2026!";

        String encoded = encoder.encode(rawPassword);

        assertThat(encoded).startsWith("$argon2id$");
        assertThat(encoded).isNotEqualTo(rawPassword);
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
        assertThat(encoder.matches("wrong-password", encoded)).isFalse();
    }

    @Test
    void samePasswordMustProduceDifferentSaltedHashes() {
        String first = encoder.encode("Admin-Pass-2026!");
        String second = encoder.encode("Admin-Pass-2026!");

        assertThat(first).isNotEqualTo(second);
        assertThat(encoder.matches("Admin-Pass-2026!", first)).isTrue();
        assertThat(encoder.matches("Admin-Pass-2026!", second)).isTrue();
    }
}

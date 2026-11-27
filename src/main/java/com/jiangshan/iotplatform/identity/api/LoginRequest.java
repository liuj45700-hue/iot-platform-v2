package com.jiangshan.iotplatform.identity.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank
        @Pattern(regexp = "^[a-z0-9][a-z0-9-]{1,61}[a-z0-9]$")
        String tenantSlug,

        @NotBlank @Email @Size(max = 254)
        String email,

        @NotBlank @Size(min = 12, max = 128)
        String password
) {
}

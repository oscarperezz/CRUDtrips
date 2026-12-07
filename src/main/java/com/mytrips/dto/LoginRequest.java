//· Notes -->
// Represents the playload expected from a client attempting to log in
// via POST /api/auth/login.

package com.mytrips.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password
) {
}

//· @NotBlank -->
// Rejects request where the value is omitted (null), an empty string (""), or
// only whitespace characters (" ").

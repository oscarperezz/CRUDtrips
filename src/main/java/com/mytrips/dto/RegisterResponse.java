//· Notes -->
// This is the DTO sent back to the user immediately after an account is 
// created via POST /api/auth/register.

package com.mytrips.dto;

import java.time.Instant;

public record RegisterResponse(
        Long id,                        // Unique numeric primary key.
        String username,                // Username.
        String email,                   // Email.
        String role,                    // Authorization role.
        Instant createdAt               // Exact UTC timestamp.
) {
}

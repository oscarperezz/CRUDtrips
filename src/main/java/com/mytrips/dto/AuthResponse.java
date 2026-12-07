//· Notes -->
// Represents the playload return to the client when a user successfully
// logs in.

package com.mytrips.dto;

public record AuthResponse(
        String token,           // The signed, encoded JSON WEB Token (JWT)
        String type,            // The token scheme identifier.
        long expiresIn          // The token TTL.
) {
}

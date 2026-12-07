//! Notes -->
// Custom business exception used to prevent collisions.
// When a new user calls register, the service checks if the chosen username
// or email already exists in the database.

package com.mytrips.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

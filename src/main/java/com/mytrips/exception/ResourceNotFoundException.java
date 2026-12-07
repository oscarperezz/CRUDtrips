//! Notes -->
// Custom business exception used to signal missing data.
// Thrown when a requested resource (such as a trip or user by ID)
// cannot be found in the database, mapping to an HTTP 404 Not Found.

package com.mytrips.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

//! Notes -->
// Custom business exception that that protects personal travel records.
// If userA tries to access data from userB, TripService immediately
// interrupts the execution by throwing this exception.

package com.mytrips.exception;

public class AccessDeniedResourceException extends RuntimeException {
    public AccessDeniedResourceException(String message) {
        super(message);
    }
}

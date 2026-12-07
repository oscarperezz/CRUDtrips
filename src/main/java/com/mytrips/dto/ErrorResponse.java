//· Notes --> 
// Standarizes every error message across the entire application.

package com.mytrips.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)  // Omits any field whose value is null.
public record ErrorResponse(
        Instant timestamp,      // Represents the exact momento the error ocurred.
        int status,             // Numeric HTTP status code.
        String error,           // Standard HTTP reason phrase.
        String message,         // Human-readable description of the error.
        String path,            // URI endpoint where the request originated.
        Map<String, String> fieldErrors
) {
    public ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
        this(timestamp, status, error, message, path, null);
    }
}


//· Example --> 
//  "timestamp": "2026-10-19T17:00:00Z",
//  "status": 404,
//  "error": "Not Found",
//  "message": "Resource with id 5 not found",
//  "path": "/api/trips/5"
//· Notes -->
// The outgoing DTO sent back to the client whenever a trip is created,
// retrieved or updated.

package com.mytrips.dto;

import com.mytrips.model.TripStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TripResponse(
        Long id,
        String destination,
        String country,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal budget,
        TripStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}

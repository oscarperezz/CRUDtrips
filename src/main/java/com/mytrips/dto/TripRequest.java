//· Notes -->
// TripRequest is the incoming DTO used as the form template when a client
// creates or updates a trip.

//· Creates --> POST /api/trips
//· Updates --> POST /api/trips/{id}

package com.mytrips.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mytrips.model.TripStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripRequest(
        @NotBlank(message = "Destination is required")
        @Size(max = 100, message = "Destination must be at most 100 characters")
        String destination,

        @NotBlank(message = "Country is required")
        @Size(max = 100, message = "Country must be at most 100 characters")
        String country,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotNull(message = "Budget is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Budget must be zero or positive")
        @Digits(integer = 10, fraction = 2, message = "Budget must have at most 10 integer digits and 2 decimal places")
        BigDecimal budget,

        @NotNull(message = "Status is required")
        TripStatus status,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes
) {
    @JsonIgnore
    @AssertTrue(message = "End date must be on or after start date")
    public boolean isDateRangeValid() {
        if (startDate == null || endDate == null) {
            return true;
        }
        return !endDate.isBefore(startDate);
    }
}

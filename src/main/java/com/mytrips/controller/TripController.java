package com.mytrips.controller;

import com.mytrips.dto.TripRequest;
import com.mytrips.dto.TripResponse;
import com.mytrips.model.TripStatus;
import com.mytrips.service.TripService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips")

public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @Valid @RequestBody TripRequest request,
            Authentication authentication
    ) {
        TripResponse response = tripService.createTrip(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<TripResponse>> getTrips(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TripStatus status,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String destination,
            Authentication authentication
    ) {
        Page<TripResponse> trips = tripService.getTrips(
                authentication.getName(),
                status,
                country,
                destination,
                page,
                size
        );
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(tripService.getTripById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TripResponse> updateTrip(
            @PathVariable Long id,
            @Valid @RequestBody TripRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(tripService.updateTrip(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrip(
            @PathVariable Long id,
            Authentication authentication
    ) {
        tripService.deleteTrip(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}

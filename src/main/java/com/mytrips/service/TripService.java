//* Notes -->
// Servicio principal para la gestión de viajes.
// - Aplica multitenancy lógico: todas las operaciones validan la propiedad mediante getOwnedTripOrThrow.
// - Implementa filtrado dinámico seguro con JpaSpecificationExecutor y Criteria API.
// - Maneja paginación protegida (máximo 100 elementos por página) y ordenación por createdAt descendente.

package com.mytrips.service;

import com.mytrips.dto.TripRequest;
import com.mytrips.dto.TripResponse;
import com.mytrips.exception.AccessDeniedResourceException;
import com.mytrips.exception.ResourceNotFoundException;
import com.mytrips.model.Trip;
import com.mytrips.model.TripStatus;
import com.mytrips.model.User;
import com.mytrips.repository.TripRepository;
import com.mytrips.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class TripService {

    private static final Logger log = LoggerFactory.getLogger(TripService.class);

    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public TripService(TripRepository tripRepository, UserRepository userRepository) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TripResponse createTrip(TripRequest request, String username) {
        User user = getUserByUsername(username);

        Trip trip = new Trip();
        applyRequestFields(trip, request);
        trip.setUser(user);

        Trip saved = tripRepository.save(trip);
        log.info("User '{}' created trip id={}", username, saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<TripResponse> getTrips(
            String username,
            TripStatus status,
            String country,
            String destination,
            int page,
            int size
    ) {
        User user = getUserByUsername(username);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Trip> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("country")), "%" + country.trim().toLowerCase() + "%"));
            }
            if (destination != null && !destination.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("destination")), "%" + destination.trim().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return tripRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long id, String username) {
        Trip trip = getOwnedTripOrThrow(id, username);
        return toResponse(trip);
    }

    @Transactional
    public TripResponse updateTrip(Long id, TripRequest request, String username) {
        Trip trip = getOwnedTripOrThrow(id, username);
        applyRequestFields(trip, request);

        Trip updated = tripRepository.save(trip);
        log.info("User '{}' updated trip id={}", username, updated.getId());
        return toResponse(updated);
    }

    @Transactional
    public void deleteTrip(Long id, String username) {
        Trip trip = getOwnedTripOrThrow(id, username);
        tripRepository.delete(trip);
        log.info("User '{}' deleted trip id={}", username, id);
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User '" + username + "' not found"));
    }

    private Trip getOwnedTripOrThrow(Long id, String username) {
        User currentUser = getUserByUsername(username);
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip with id " + id + " not found"));

        if (!trip.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedResourceException("You do not have permission to access this trip");
        }
        return trip;
    }

    private void applyRequestFields(Trip trip, TripRequest request) {
        trip.setDestination(request.destination().trim());
        trip.setCountry(request.country().trim());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        trip.setBudget(request.budget());
        trip.setStatus(request.status());
        trip.setNotes(request.notes() != null ? request.notes().trim() : null);
    }

    private TripResponse toResponse(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getDestination(),
                trip.getCountry(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getBudget(),
                trip.getStatus(),
                trip.getNotes(),
                trip.getCreatedAt(),
                trip.getUpdatedAt()
        );
    }
}

package com.shipfast.service;

import com.shipfast.domain.DeliveryTrip;
import com.shipfast.domain.TripStatus;
import com.shipfast.domain.Vehicle;
import com.shipfast.dto.CreateTripRequest;
import com.shipfast.exception.InsufficientCapacityException;
import com.shipfast.repository.DeliveryTripRepository;
import com.shipfast.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
public class DeliveryTripService {

    private final DeliveryTripRepository tripRepository;
    private final VehicleRepository vehicleRepository;

    public DeliveryTripService(DeliveryTripRepository tripRepository, VehicleRepository vehicleRepository) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public DeliveryTrip createTrip(CreateTripRequest request) {
        log.info("Creating trip for vehicle {} to {}", request.vehicleId(), request.destination());
        validateTripRequest(request);

        Vehicle vehicle = findAndValidateVehicle(request);

        DeliveryTrip trip = new DeliveryTrip();
        trip.setVehicle(vehicle);
        trip.setDestination(request.destination());
        trip.setCargoWeightKg(request.cargoWeightKg());
        trip.setDistanceKm(request.distanceKm());
        trip.setStatus(TripStatus.PENDING);

        DeliveryTrip saved = tripRepository.save(trip);
        log.info("Trip created with id {}", saved.getId());
        return saved;
    }

    private void validateTripRequest(CreateTripRequest request) {
        if (request.destination() == null || request.destination().isBlank()) {
            log.warn("Destination is null or empty");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destination cannot be null or empty");
        }
        if (request.distanceKm() <= 0) {
            log.warn("Distance is not positive: {}", request.distanceKm());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Distance must be greater than zero");
        }
        if (request.cargoWeightKg() <= 0) {
            log.warn("Cargo weight is not positive: {}", request.cargoWeightKg());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cargo weight must be greater than zero");
        }
    }

    private Vehicle findAndValidateVehicle(CreateTripRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> {
                    log.warn("Vehicle not found: {}", request.vehicleId());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
                });

        if (request.cargoWeightKg() > vehicle.getMaxCapacityKg()) {
            log.warn("Capacity exceeded for vehicle {}: {} > {}", request.vehicleId(), request.cargoWeightKg(), vehicle.getMaxCapacityKg());
            throw new InsufficientCapacityException("Cargo weight exceeds vehicle max capacity");
        }
        return vehicle;
    }

    @Transactional
    public DeliveryTrip completeTrip(Long tripId) {
        log.info("Completing trip {}", tripId);

        DeliveryTrip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> {
                    log.warn("Trip not found: {}", tripId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found");
                });

        Vehicle vehicle = trip.getVehicle();
        double roundedConsumption = roundToTwoDecimals(trip.getDistanceKm() / vehicle.getFuelEfficiency());
        trip.setFuelConsumptionLiters(roundedConsumption);
        trip.setStatus(TripStatus.COMPLETED);

        DeliveryTrip updated = tripRepository.save(trip);
        log.info("Trip {} completed with consumption {} L", tripId, roundedConsumption);
        return updated;
    }

    private double roundToTwoDecimals(double value) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public List<DeliveryTrip> getAllTrips() {
        log.debug("Fetching all trips");
        return tripRepository.findAll();
    }
}

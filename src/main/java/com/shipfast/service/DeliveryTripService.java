package com.shipfast.service;

import com.shipfast.domain.DeliveryTrip;
import com.shipfast.domain.TripStatus;
import com.shipfast.domain.Vehicle;
import com.shipfast.dto.CreateTripRequest;
import com.shipfast.exception.InsufficientCapacityException;
import com.shipfast.repository.DeliveryTripRepository;
import com.shipfast.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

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
        validateTripRequest(request);

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));

        if (request.cargoWeightKg() > vehicle.getMaxCapacityKg()) {
            throw new InsufficientCapacityException("Cargo weight exceeds vehicle max capacity");
        }

        DeliveryTrip trip = new DeliveryTrip();
        trip.setVehicle(vehicle);
        trip.setDestination(request.destination());
        trip.setCargoWeightKg(request.cargoWeightKg());
        trip.setDistanceKm(request.distanceKm());
        trip.setStatus(TripStatus.PENDING);

        return tripRepository.save(trip);
    }

    @Transactional
    public DeliveryTrip completeTrip(Long tripId) {
        DeliveryTrip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));

        Vehicle vehicle = trip.getVehicle();
        double consumption = trip.getDistanceKm() / vehicle.getFuelEfficiency();
        trip.setFuelConsumptionLiters(consumption);
        trip.setStatus(TripStatus.COMPLETED);

        return tripRepository.save(trip);
    }

    public List<DeliveryTrip> getAllTrips() {
        return tripRepository.findAll();
    }

    private void validateTripRequest(CreateTripRequest request) {
        if (request.destination() == null || request.destination().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destination cannot be null or empty");
        }
        if (request.distanceKm() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Distance must be greater than zero");
        }
        if (request.cargoWeightKg() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cargo weight must be greater than zero");
        }
    }
}
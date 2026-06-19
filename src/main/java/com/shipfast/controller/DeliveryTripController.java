package com.shipfast.controller;

import com.shipfast.domain.DeliveryTrip;
import com.shipfast.domain.Vehicle;
import com.shipfast.dto.CreateTripRequest;
import com.shipfast.dto.CreateVehicleRequest;
import com.shipfast.service.DeliveryTripService;
import com.shipfast.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/trips")
public class DeliveryTripController {

    private final DeliveryTripService tripService;
    private final VehicleService vehicleService;

    public DeliveryTripController(DeliveryTripService tripService, VehicleService vehicleService) {
        this.tripService = tripService;
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new delivery trip")
    public DeliveryTrip createTrip(@RequestBody @Valid CreateTripRequest request) {
        log.info("Received request to create trip for vehicle {}", request.vehicleId());
        return tripService.createTrip(request);
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete a trip", description = "Changes status to COMPLETED and calculates fuel consumption")
    public DeliveryTrip completeTrip(@PathVariable Long id) {
        log.info("Received request to complete trip {}", id);
        return tripService.completeTrip(id);
    }

    @GetMapping
    @Operation(summary = "List all trips")
    @ApiResponse(responseCode = "200", description = "List of trips returned successfully")
    public List<DeliveryTrip> listTrips() {
        log.debug("Received request to list all trips");
        return tripService.getAllTrips();
    }

    @PostMapping("/vehicle")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new vehicle")
    public Vehicle createVehicle(@RequestBody @Valid CreateVehicleRequest request) {
        log.info("Received request to create vehicle with plate {}", request.licensePlate());
        return vehicleService.createVehicle(request);
    }
}

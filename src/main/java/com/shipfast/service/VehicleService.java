package com.shipfast.service;

import com.shipfast.domain.Vehicle;
import com.shipfast.dto.CreateVehicleRequest;
import com.shipfast.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
public class
VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public Vehicle createVehicle(CreateVehicleRequest request) {
        log.info("Creating vehicle with plate {}", request.licensePlate());

        if (vehicleRepository.findByLicensePlate(request.licensePlate()).isPresent()) {
            log.warn("License plate already exists: {}", request.licensePlate());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "License plate already exists");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(request.licensePlate());
        vehicle.setMaxCapacityKg(request.maxCapacityKg());
        vehicle.setFuelEfficiency(request.fuelEfficiency());

        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle created with id {}", saved.getId());
        return saved;
    }
}

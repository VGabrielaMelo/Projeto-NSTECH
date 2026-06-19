package com.shipfast.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateVehicleRequest(
        @NotBlank String licensePlate,
        @NotNull @Positive Double maxCapacityKg,
        @NotNull @Positive Double fuelEfficiency
) {}

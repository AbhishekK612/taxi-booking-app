package com.taxi.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VehicleRequest(
    @NotBlank @Size(max = 30) String plateNumber,
    @NotBlank @Size(max = 100) String model,
    @NotBlank @Size(max = 30) String type,
    boolean available,
    Long driverId
) {}

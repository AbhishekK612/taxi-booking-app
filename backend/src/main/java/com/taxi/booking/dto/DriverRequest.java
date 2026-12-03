package com.taxi.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DriverRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Size(max = 30) String phone,
    @NotBlank @Size(max = 50) String licenseNumber,
    boolean available
) {}

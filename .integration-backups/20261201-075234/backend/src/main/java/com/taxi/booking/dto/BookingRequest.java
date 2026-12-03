package com.taxi.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record BookingRequest(
    @NotNull Long userId,
    Long vehicleId,
    @NotBlank String pickupLocation,
    @NotBlank String dropoffLocation,
    @NotNull @Future Instant pickupTime
) {}

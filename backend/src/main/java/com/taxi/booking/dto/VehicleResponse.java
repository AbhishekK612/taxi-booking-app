package com.taxi.booking.dto;

import java.time.Instant;

public record VehicleResponse(Long id, String plateNumber, String model, String type, boolean available, Long driverId, Instant createdAt) {}

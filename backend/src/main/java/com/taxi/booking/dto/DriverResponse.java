package com.taxi.booking.dto;

import java.time.Instant;

public record DriverResponse(Long id, String name, String phone, String licenseNumber, boolean available, Instant createdAt) {}

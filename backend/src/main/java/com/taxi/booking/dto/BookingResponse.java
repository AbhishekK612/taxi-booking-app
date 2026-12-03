package com.taxi.booking.dto;

import com.taxi.booking.entity.BookingStatus;
import java.time.Instant;

public record BookingResponse(Long id, Long userId, Long vehicleId, String pickupLocation, String dropoffLocation, Instant pickupTime, BookingStatus status, Instant createdAt) {}

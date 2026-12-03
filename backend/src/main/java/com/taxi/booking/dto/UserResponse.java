package com.taxi.booking.dto;

import com.taxi.booking.entity.Role;
import java.time.Instant;

public record UserResponse(Long id, String name, String email, String phone, Role role, boolean enabled, Instant createdAt) {}

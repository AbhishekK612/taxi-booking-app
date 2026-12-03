package com.taxi.booking.service;

import com.taxi.booking.dto.*;
import com.taxi.booking.entity.User;
import com.taxi.booking.exception.ResourceNotFoundException;
import com.taxi.booking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) { this.users = users; }

    public static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole(), user.isEnabled(), user.getCreatedAt());
    }

    public UserResponse get(Long id) {
        return toResponse(users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)));
    }

    public List<UserResponse> all() {
        return users.findAll().stream().map(UserService::toResponse).toList();
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(request.phone());
        return toResponse(users.save(user));
    }
}

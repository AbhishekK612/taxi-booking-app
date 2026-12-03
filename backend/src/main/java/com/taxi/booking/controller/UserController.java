package com.taxi.booking.controller;

import com.taxi.booking.dto.UpdateUserRequest;
import com.taxi.booking.dto.UserResponse;
import com.taxi.booking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }

    @GetMapping
    public List<UserResponse> all() { return users.all(); }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) { return users.get(id); }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return users.update(id, request);
    }
}

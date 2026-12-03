package com.taxi.booking.controller;

import com.taxi.booking.dto.BookingRequest;
import com.taxi.booking.dto.BookingResponse;
import com.taxi.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;
    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest request, Authentication authentication) {
        return bookings.create(request, authentication);
    }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id, Authentication authentication) {
        return bookings.get(id, authentication);
    }

    @GetMapping("/user/{userId}")
    public List<BookingResponse> allForUser(@PathVariable Long userId, Authentication authentication) {
        return bookings.allForUser(userId, authentication);
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication authentication) {
        return bookings.cancel(id, authentication);
    }
}

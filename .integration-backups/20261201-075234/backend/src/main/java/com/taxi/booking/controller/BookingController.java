package com.taxi.booking.controller;

import com.taxi.booking.dto.BookingRequest;
import com.taxi.booking.dto.BookingResponse;
import com.taxi.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;
    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest request) { return bookings.create(request); }

    @GetMapping("/{id}")
    public BookingResponse get(@PathVariable Long id) { return bookings.get(id); }

    @GetMapping("/user/{userId}")
    public List<BookingResponse> allForUser(@PathVariable Long userId) { return bookings.allForUser(userId); }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) { return bookings.cancel(id); }
}

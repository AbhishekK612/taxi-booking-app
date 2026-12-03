package com.taxi.booking.controller;

import com.taxi.booking.dto.DriverRequest;
import com.taxi.booking.dto.DriverResponse;
import com.taxi.booking.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {
    private final DriverService drivers;
    public DriverController(DriverService drivers) { this.drivers = drivers; }

    @GetMapping
    public List<DriverResponse> all() { return drivers.all(); }

    @GetMapping("/{id}")
    public DriverResponse get(@PathVariable Long id) { return drivers.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriverResponse create(@Valid @RequestBody DriverRequest request) { return drivers.create(request); }
}

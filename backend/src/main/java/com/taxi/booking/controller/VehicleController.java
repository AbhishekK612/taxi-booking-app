package com.taxi.booking.controller;

import com.taxi.booking.dto.VehicleRequest;
import com.taxi.booking.dto.VehicleResponse;
import com.taxi.booking.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService vehicles;
    public VehicleController(VehicleService vehicles) { this.vehicles = vehicles; }

    @GetMapping
    public List<VehicleResponse> all() { return vehicles.all(); }

    @GetMapping("/{id}")
    public VehicleResponse get(@PathVariable Long id) { return vehicles.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) { return vehicles.create(request); }
}

package com.taxi.booking.service;

import com.taxi.booking.dto.VehicleRequest;
import com.taxi.booking.dto.VehicleResponse;
import com.taxi.booking.entity.Vehicle;
import com.taxi.booking.exception.ResourceNotFoundException;
import com.taxi.booking.repository.DriverRepository;
import com.taxi.booking.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {
    private final VehicleRepository vehicles;
    private final DriverRepository drivers;

    public VehicleService(VehicleRepository vehicles, DriverRepository drivers) {
        this.vehicles = vehicles;
        this.drivers = drivers;
    }

    public List<VehicleResponse> all() { return vehicles.findAll().stream().map(VehicleService::toResponse).toList(); }
    public VehicleResponse get(Long id) { return toResponse(vehicles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id))); }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber(request.plateNumber().trim().toUpperCase());
        vehicle.setModel(request.model().trim());
        vehicle.setType(request.type().trim());
        vehicle.setAvailable(request.available());
        if (request.driverId() != null) {
            vehicle.setDriver(drivers.findById(request.driverId()).orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + request.driverId())));
        }
        return toResponse(vehicles.save(vehicle));
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(), vehicle.getPlateNumber(), vehicle.getModel(), vehicle.getType(), vehicle.isAvailable(),
            vehicle.getDriver() == null ? null : vehicle.getDriver().getId(), vehicle.getCreatedAt());
    }
}

package com.taxi.booking.service;

import com.taxi.booking.dto.DriverRequest;
import com.taxi.booking.dto.DriverResponse;
import com.taxi.booking.entity.Driver;
import com.taxi.booking.exception.ResourceNotFoundException;
import com.taxi.booking.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService {
    private final DriverRepository drivers;
    public DriverService(DriverRepository drivers) { this.drivers = drivers; }

    public List<DriverResponse> all() { return drivers.findAll().stream().map(DriverService::toResponse).toList(); }
    public DriverResponse get(Long id) { return toResponse(drivers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id))); }

    @Transactional
    public DriverResponse create(DriverRequest request) {
        Driver driver = new Driver();
        driver.setName(request.name().trim());
        driver.setPhone(request.phone().trim());
        driver.setLicenseNumber(request.licenseNumber().trim());
        driver.setAvailable(request.available());
        return toResponse(drivers.save(driver));
    }

    public static DriverResponse toResponse(Driver driver) {
        return new DriverResponse(driver.getId(), driver.getName(), driver.getPhone(), driver.getLicenseNumber(), driver.isAvailable(), driver.getCreatedAt());
    }
}

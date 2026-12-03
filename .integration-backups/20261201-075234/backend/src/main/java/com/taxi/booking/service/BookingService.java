package com.taxi.booking.service;

import com.taxi.booking.dto.BookingRequest;
import com.taxi.booking.dto.BookingResponse;
import com.taxi.booking.entity.Booking;
import com.taxi.booking.entity.BookingStatus;
import com.taxi.booking.exception.ResourceNotFoundException;
import com.taxi.booking.repository.BookingRepository;
import com.taxi.booking.repository.UserRepository;
import com.taxi.booking.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final UserRepository users;
    private final VehicleRepository vehicles;

    public BookingService(BookingRepository bookings, UserRepository users, VehicleRepository vehicles) {
        this.bookings = bookings;
        this.users = users;
        this.vehicles = vehicles;
    }

    @Transactional
    public BookingResponse create(BookingRequest request) {
        Booking booking = new Booking();
        booking.setUser(users.findById(request.userId()).orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId())));
        if (request.vehicleId() != null) {
            booking.setVehicle(vehicles.findById(request.vehicleId()).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.vehicleId())));
        }
        booking.setPickupLocation(request.pickupLocation().trim());
        booking.setDropoffLocation(request.dropoffLocation().trim());
        booking.setPickupTime(request.pickupTime());
        return toResponse(bookings.save(booking));
    }

    public BookingResponse get(Long id) {
        return toResponse(bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id)));
    }

    public List<BookingResponse> allForUser(Long userId) {
        if (!users.existsById(userId)) throw new ResourceNotFoundException("User not found: " + userId);
        return bookings.findByUserIdOrderByCreatedAtDesc(userId).stream().map(BookingService::toResponse).toList();
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
        if (booking.getStatus() == BookingStatus.CANCELLED) return toResponse(booking);
        if (booking.getStatus() == BookingStatus.COMPLETED) throw new IllegalStateException("A completed booking cannot be cancelled");
        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(bookings.save(booking));
    }

    public static BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getUser().getId(),
            booking.getVehicle() == null ? null : booking.getVehicle().getId(),
            booking.getPickupLocation(), booking.getDropoffLocation(), booking.getPickupTime(), booking.getStatus(), booking.getCreatedAt());
    }
}

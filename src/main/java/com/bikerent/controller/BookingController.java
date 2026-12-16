package com.bikerent.controller;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.Role;
import com.bikerent.model.User;
import com.bikerent.service.AuthService;
import com.bikerent.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AuthService authService;

    public BookingController(BookingService bookingService, AuthService authService) {
        this.bookingService = bookingService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<BookingDto> createBooking(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @Valid @RequestBody CreateBookingRequest request) {
        User customer = authService.requireUser(token, Role.CUSTOMER);
        return ResponseEntity.ok(bookingService.createBooking(customer, request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingDto>> myBookings(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        User customer = authService.requireUser(token, Role.CUSTOMER);
        return ResponseEntity.ok(bookingService.getCustomerBookings(customer));
    }

    @GetMapping("/my/active")
    public ResponseEntity<List<BookingDto>> myActiveBookings(
            @RequestHeader(value = "X-Auth-Token", required = false) String token) {
        User customer = authService.requireUser(token, Role.CUSTOMER);
        return ResponseEntity.ok(bookingService.getActiveBookings(customer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBooking(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id) {
        User user = authService.requireUser(token, Role.CUSTOMER, Role.ADMIN);
        return ResponseEntity.ok(bookingService.getBooking(user, id));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<PickupRequestDto> returnBike(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody ReturnBikeRequest request) {
        User customer = authService.requireUser(token, Role.CUSTOMER);
        return ResponseEntity.ok(bookingService.returnBike(customer, id, request));
    }

    @PostMapping("/{id}/area-modification")
    public ResponseEntity<BookingDto> requestAreaModification(
            @RequestHeader(value = "X-Auth-Token", required = false) String token,
            @PathVariable Long id,
            @Valid @RequestBody AreaModificationRequest request) {
        User customer = authService.requireUser(token, Role.CUSTOMER);
        return ResponseEntity.ok(bookingService.requestAreaModification(customer, id, request));
    }
}

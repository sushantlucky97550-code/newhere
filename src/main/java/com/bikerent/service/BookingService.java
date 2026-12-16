package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.*;
import com.bikerent.repository.BikeRepository;
import com.bikerent.repository.BookingRepository;
import com.bikerent.repository.PickupRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BikeRepository bikeRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final TrackingService trackingService;

    public BookingService(BookingRepository bookingRepository,
                          BikeRepository bikeRepository,
                          PickupRequestRepository pickupRequestRepository,
                          TrackingService trackingService) {
        this.bookingRepository = bookingRepository;
        this.bikeRepository = bikeRepository;
        this.pickupRequestRepository = pickupRequestRepository;
        this.trackingService = trackingService;
    }

    @Transactional
    public BookingDto createBooking(User customer, CreateBookingRequest req) {
        if (!req.endTime().isAfter(req.startTime())) {
            throw ApiException.badRequest("Rental end time must be after start time.");
        }

        Bike bike = bikeRepository.findById(req.bikeId())
                .orElseThrow(() -> ApiException.notFound("Selected motorcycle not found."));

        if (bike.getStatus() != BikeStatus.AVAILABLE) {
            throw ApiException.conflict("Motorcycle is not available for booking (current status: " + bike.getStatus() + ").");
        }

        if (bookingRepository.existsByBikeIdAndStatus(bike.getId(), BookingStatus.ACTIVE)) {
            throw ApiException.conflict("Double booking prevented: this motorcycle already has an active booking.");
        }

        long minutes = Duration.between(req.startTime(), req.endTime()).toMinutes();
        double hours = Math.max(1.0, Math.ceil(minutes / 60.0));
        double totalCost = Math.round(hours * bike.getHourlyRate() * 100.0) / 100.0;

        bike.setStatus(BikeStatus.RENTED);
        bikeRepository.save(bike);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setBike(bike);
        booking.setStartTime(req.startTime());
        booking.setEndTime(req.endTime());
        booking.setPermittedAreaName(req.permittedAreaName().trim());
        booking.setPermittedCenterLat(req.permittedCenterLat());
        booking.setPermittedCenterLng(req.permittedCenterLng());
        booking.setPermittedRadiusKm(req.permittedRadiusKm());
        booking.setAreaModificationStatus(AreaModStatus.NONE);
        booking.setStatus(BookingStatus.ACTIVE);
        booking.setTotalEstimatedCost(totalCost);

        booking = bookingRepository.save(booking);

        // Record initial GPS position when rental starts
        trackingService.recordLocation(new TrackLocationRequest(
                bike.getId(),
                booking.getId(),
                bike.getCurrentLat(),
                bike.getCurrentLng(),
                TrackingSource.SIMULATED_GPS
        ));

        return BookingDto.from(booking);
    }

    public List<BookingDto> getCustomerBookings(User customer) {
        return bookingRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(BookingDto::from)
                .toList();
    }

    public List<BookingDto> getActiveBookings(User customer) {
        return bookingRepository.findByCustomerIdAndStatus(customer.getId(), BookingStatus.ACTIVE)
                .stream()
                .map(BookingDto::from)
                .toList();
    }

    public BookingDto getBooking(User requester, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> ApiException.notFound("Booking not found."));
        if (requester.getRole() != Role.ADMIN && !booking.getCustomer().getId().equals(requester.getId())) {
            throw ApiException.forbidden("You cannot view another customer's booking.");
        }
        return BookingDto.from(booking);
    }

    @Transactional
    public PickupRequestDto returnBike(User customer, Long bookingId, ReturnBikeRequest req) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> ApiException.notFound("Booking not found."));

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("You can only return your own rental.");
        }

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw ApiException.conflict("Cannot return bike: this booking is not active (status: " + booking.getStatus() + ").");
        }

        if (pickupRequestRepository.findByBookingId(bookingId).isPresent()) {
            throw ApiException.conflict("Pickup request already exists for this booking.");
        }

        LocalDateTime now = LocalDateTime.now();
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setReturnedAt(now);
        booking.setReturnLat(req.returnLat());
        booking.setReturnLng(req.returnLng());
        booking.setReturnAddress(req.returnAddress().trim());
        bookingRepository.save(booking);

        Bike bike = booking.getBike();
        bike.setStatus(BikeStatus.AWAITING_PICKUP);
        bike.setCurrentLat(req.returnLat());
        bike.setCurrentLng(req.returnLng());
        bike.setLastParkedAddress(req.returnAddress().trim());
        bikeRepository.save(bike);

        // Record parked submission & validate final boundary
        trackingService.recordLocation(new TrackLocationRequest(
                bike.getId(),
                booking.getId(),
                req.returnLat(),
                req.returnLng(),
                TrackingSource.PARKED_SUBMISSION
        ));

        PickupRequest pickup = new PickupRequest();
        pickup.setBooking(booking);
        pickup.setBike(bike);
        pickup.setPickupLat(req.returnLat());
        pickup.setPickupLng(req.returnLng());
        pickup.setPickupAddress(req.returnAddress().trim());
        pickup.setStatus(PickupStatus.PENDING);

        pickup = pickupRequestRepository.save(pickup);
        return PickupRequestDto.from(pickup);
    }

    @Transactional
    public BookingDto requestAreaModification(User customer, Long bookingId, AreaModificationRequest req) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> ApiException.notFound("Booking not found."));
        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw ApiException.forbidden("You can only modify your own active booking.");
        }
        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw ApiException.conflict("Permitted area can only be modified for an active booking.");
        }

        booking.setAreaModificationStatus(AreaModStatus.PENDING);
        booking.setRequestedAreaName(req.requestedAreaName().trim());
        booking.setRequestedCenterLat(req.requestedCenterLat());
        booking.setRequestedCenterLng(req.requestedCenterLng());
        booking.setRequestedRadiusKm(req.requestedRadiusKm());
        booking.setAreaModificationReason(req.reason().trim());
        return BookingDto.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingDto decideAreaModification(Long bookingId, boolean approved) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> ApiException.notFound("Booking not found."));
        if (booking.getAreaModificationStatus() != AreaModStatus.PENDING) {
            throw ApiException.conflict("No pending area modification request on this booking.");
        }

        if (approved) {
            booking.setPermittedAreaName(booking.getRequestedAreaName());
            booking.setPermittedCenterLat(booking.getRequestedCenterLat());
            booking.setPermittedCenterLng(booking.getRequestedCenterLng());
            booking.setPermittedRadiusKm(booking.getRequestedRadiusKm());
            booking.setAreaModificationStatus(AreaModStatus.APPROVED);
        } else {
            booking.setAreaModificationStatus(AreaModStatus.REJECTED);
        }
        return BookingDto.from(bookingRepository.save(booking));
    }
}

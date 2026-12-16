package com.bikerent.dto;

import com.bikerent.model.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public final class ApiDtos {
    private ApiDtos() {}

    // --- Auth DTOs ---
    public record RegisterRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Valid email required") String email,
            @NotBlank(message = "Password is required") @Size(min = 4, message = "Password must be at least 4 characters") String password,
            @NotBlank(message = "Phone is required") String phone,
            Role role,
            String licenseNumber,
            String vehicleInfo,
            String activeZone
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record AuthResponse(
            String token,
            UserDto user,
            DriverDto driver
    ) {}

    public record UserDto(
            Long id,
            String name,
            String email,
            String phone,
            Role role,
            LocalDateTime createdAt
    ) {
        public static UserDto from(User u) {
            return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(), u.getCreatedAt());
        }
    }

    // --- Bike DTOs ---
    public record BikeRequest(
            @NotBlank(message = "Model name is required") String modelName,
            @NotBlank(message = "Brand is required") String brand,
            @NotBlank(message = "Registration number is required") String registrationNumber,
            @NotNull(message = "Hourly rate is required") @Positive(message = "Hourly rate must be positive") Double hourlyRate,
            BikeStatus status,
            String imageUrl,
            @NotNull(message = "Latitude is required") Double currentLat,
            @NotNull(message = "Longitude is required") Double currentLng,
            String lastParkedAddress,
            String description,
            Integer engineCc,
            String fuelType
    ) {}

    public record BikeDto(
            Long id,
            String modelName,
            String brand,
            String registrationNumber,
            Double hourlyRate,
            BikeStatus status,
            String imageUrl,
            Double currentLat,
            Double currentLng,
            String lastParkedAddress,
            String description,
            Integer engineCc,
            String fuelType
    ) {
        public static BikeDto from(Bike b) {
            return new BikeDto(
                    b.getId(), b.getModelName(), b.getBrand(), b.getRegistrationNumber(),
                    b.getHourlyRate(), b.getStatus(), b.getImageUrl(),
                    b.getCurrentLat(), b.getCurrentLng(), b.getLastParkedAddress(),
                    b.getDescription(), b.getEngineCc(), b.getFuelType()
            );
        }
    }

    // --- Booking DTOs ---
    public record CreateBookingRequest(
            @NotNull(message = "Bike ID is required") Long bikeId,
            @NotNull(message = "Start time is required") LocalDateTime startTime,
            @NotNull(message = "End time is required") LocalDateTime endTime,
            @NotBlank(message = "Permitted area name is required") String permittedAreaName,
            @NotNull(message = "Permitted center latitude is required") Double permittedCenterLat,
            @NotNull(message = "Permitted center longitude is required") Double permittedCenterLng,
            @NotNull(message = "Permitted radius is required") @Positive(message = "Radius must be positive") Double permittedRadiusKm
    ) {}

    public record ReturnBikeRequest(
            @NotNull(message = "Return latitude is required") Double returnLat,
            @NotNull(message = "Return longitude is required") Double returnLng,
            @NotBlank(message = "Parking address/location description is required") String returnAddress
    ) {}

    public record AreaModificationRequest(
            @NotBlank(message = "Requested area name is required") String requestedAreaName,
            @NotNull(message = "Requested center latitude is required") Double requestedCenterLat,
            @NotNull(message = "Requested center longitude is required") Double requestedCenterLng,
            @NotNull(message = "Requested radius is required") @Positive Double requestedRadiusKm,
            @NotBlank(message = "Reason is required") String reason
    ) {}

    public record AreaDecisionRequest(
            boolean approved
    ) {}

    public record BookingDto(
            Long id,
            UserDto customer,
            BikeDto bike,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String permittedAreaName,
            Double permittedCenterLat,
            Double permittedCenterLng,
            Double permittedRadiusKm,
            AreaModStatus areaModificationStatus,
            String requestedAreaName,
            Double requestedCenterLat,
            Double requestedCenterLng,
            Double requestedRadiusKm,
            String areaModificationReason,
            BookingStatus status,
            Double totalEstimatedCost,
            LocalDateTime returnedAt,
            Double returnLat,
            Double returnLng,
            String returnAddress,
            LocalDateTime createdAt
    ) {
        public static BookingDto from(Booking b) {
            return new BookingDto(
                    b.getId(), UserDto.from(b.getCustomer()), BikeDto.from(b.getBike()),
                    b.getStartTime(), b.getEndTime(),
                    b.getPermittedAreaName(), b.getPermittedCenterLat(), b.getPermittedCenterLng(), b.getPermittedRadiusKm(),
                    b.getAreaModificationStatus(), b.getRequestedAreaName(),
                    b.getRequestedCenterLat(), b.getRequestedCenterLng(), b.getRequestedRadiusKm(),
                    b.getAreaModificationReason(), b.getStatus(), b.getTotalEstimatedCost(),
                    b.getReturnedAt(), b.getReturnLat(), b.getReturnLng(), b.getReturnAddress(),
                    b.getCreatedAt()
            );
        }
    }

    // --- Driver & Pickup DTOs ---
    public record DriverDto(
            Long id,
            UserDto user,
            String licenseNumber,
            String vehicleInfo,
            Double currentLat,
            Double currentLng,
            boolean available,
            String activeZone
    ) {
        public static DriverDto from(Driver d) {
            return new DriverDto(
                    d.getId(), UserDto.from(d.getUser()), d.getLicenseNumber(), d.getVehicleInfo(),
                    d.getCurrentLat(), d.getCurrentLng(), d.isAvailable(), d.getActiveZone()
            );
        }
    }

    public record DriverLocationUpdateRequest(
            @NotNull Double currentLat,
            @NotNull Double currentLng,
            Boolean available
    ) {}

    public record DeliverBikeRequest(
            Double deliveryLat,
            Double deliveryLng,
            String deliveryHubAddress
    ) {}

    public record PickupRequestDto(
            Long id,
            Long bookingId,
            String customerName,
            String customerPhone,
            BikeDto bike,
            DriverDto driver,
            Double pickupLat,
            Double pickupLng,
            String pickupAddress,
            PickupStatus status,
            LocalDateTime createdAt,
            LocalDateTime acceptedAt,
            LocalDateTime collectedAt,
            LocalDateTime deliveredAt,
            String deliveryHubAddress
    ) {
        public static PickupRequestDto from(PickupRequest p) {
            return new PickupRequestDto(
                    p.getId(),
                    p.getBooking().getId(),
                    p.getBooking().getCustomer().getName(),
                    p.getBooking().getCustomer().getPhone(),
                    BikeDto.from(p.getBike()),
                    p.getDriver() != null ? DriverDto.from(p.getDriver()) : null,
                    p.getPickupLat(),
                    p.getPickupLng(),
                    p.getPickupAddress(),
                    p.getStatus(),
                    p.getCreatedAt(),
                    p.getAcceptedAt(),
                    p.getCollectedAt(),
                    p.getDeliveredAt(),
                    p.getDeliveryHubAddress()
            );
        }
    }

    // --- Tracking DTOs ---
    public record TrackLocationRequest(
            @NotNull Long bikeId,
            Long bookingId,
            @NotNull Double latitude,
            @NotNull Double longitude,
            @NotNull TrackingSource trackingSource
    ) {}

    public record LocationRecordDto(
            Long id,
            Long bikeId,
            String bikeModel,
            String registrationNumber,
            Long bookingId,
            Double latitude,
            Double longitude,
            TrackingSource trackingSource,
            boolean insidePermittedArea,
            String violationMessage,
            LocalDateTime recordedAt,
            Double distanceFromCenterKm
    ) {
        public static LocationRecordDto from(LocationRecord lr, Double distanceKm) {
            return new LocationRecordDto(
                    lr.getId(),
                    lr.getBike().getId(),
                    lr.getBike().getModelName(),
                    lr.getBike().getRegistrationNumber(),
                    lr.getBooking() != null ? lr.getBooking().getId() : null,
                    lr.getLatitude(),
                    lr.getLongitude(),
                    lr.getTrackingSource(),
                    lr.isInsidePermittedArea(),
                    lr.getViolationMessage(),
                    lr.getRecordedAt(),
                    distanceKm
            );
        }
    }

    // --- Admin Summary DTO ---
    public record AdminSummaryDto(
            long totalUsers,
            long totalCustomers,
            long totalBikes,
            long availableBikes,
            long rentedBikes,
            long awaitingPickupBikes,
            long maintenanceBikes,
            long registeredDrivers,
            long activeBookings,
            long completedBookings,
            long pendingPickupRequests,
            long geofenceViolations
    ) {}
}

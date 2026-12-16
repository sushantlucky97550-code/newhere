package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.*;
import com.bikerent.repository.BikeRepository;
import com.bikerent.repository.DriverRepository;
import com.bikerent.repository.PickupRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final BikeRepository bikeRepository;
    private final TrackingService trackingService;

    public DriverService(DriverRepository driverRepository,
                         PickupRequestRepository pickupRequestRepository,
                         BikeRepository bikeRepository,
                         TrackingService trackingService) {
        this.driverRepository = driverRepository;
        this.pickupRequestRepository = pickupRequestRepository;
        this.bikeRepository = bikeRepository;
        this.trackingService = trackingService;
    }

    public DriverDto getDriverProfile(User user) {
        Driver driver = getDriverEntity(user);
        return DriverDto.from(driver);
    }

    @Transactional
    public DriverDto updateDriverLocation(User user, DriverLocationUpdateRequest req) {
        Driver driver = getDriverEntity(user);
        driver.setCurrentLat(req.currentLat());
        driver.setCurrentLng(req.currentLng());
        if (req.available() != null) {
            driver.setAvailable(req.available());
        }
        return DriverDto.from(driverRepository.save(driver));
    }

    public List<PickupRequestDto> getAvailablePickupRequests() {
        return pickupRequestRepository.findByStatusOrderByCreatedAtDesc(PickupStatus.PENDING)
                .stream()
                .map(PickupRequestDto::from)
                .toList();
    }

    public List<PickupRequestDto> getMyPickupRequests(User user) {
        Driver driver = getDriverEntity(user);
        return pickupRequestRepository.findByDriverIdOrderByCreatedAtDesc(driver.getId())
                .stream()
                .map(PickupRequestDto::from)
                .toList();
    }

    @Transactional
    public PickupRequestDto acceptPickupRequest(User user, Long requestId) {
        Driver driver = getDriverEntity(user);
        PickupRequest request = pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Pickup request not found."));

        if (request.getStatus() != PickupStatus.PENDING || request.getDriver() != null) {
            throw ApiException.conflict("This pickup request has already been accepted by another driver.");
        }

        request.setDriver(driver);
        request.setStatus(PickupStatus.ACCEPTED);
        request.setAcceptedAt(LocalDateTime.now());
        return PickupRequestDto.from(pickupRequestRepository.save(request));
    }

    @Transactional
    public PickupRequestDto collectBike(User user, Long requestId) {
        Driver driver = getDriverEntity(user);
        PickupRequest request = pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Pickup request not found."));

        if (request.getDriver() == null || !request.getDriver().getId().equals(driver.getId())) {
            throw ApiException.forbidden("You are not assigned to this pickup request.");
        }
        if (request.getStatus() != PickupStatus.ACCEPTED) {
            throw ApiException.conflict("Pickup request must be in ACCEPTED state to mark as collected.");
        }

        request.setStatus(PickupStatus.COLLECTED);
        request.setCollectedAt(LocalDateTime.now());
        return PickupRequestDto.from(pickupRequestRepository.save(request));
    }

    @Transactional
    public PickupRequestDto deliverBike(User user, Long requestId, DeliverBikeRequest req) {
        Driver driver = getDriverEntity(user);
        PickupRequest request = pickupRequestRepository.findById(requestId)
                .orElseThrow(() -> ApiException.notFound("Pickup request not found."));

        if (request.getDriver() == null || !request.getDriver().getId().equals(driver.getId())) {
            throw ApiException.forbidden("You are not assigned to this pickup request.");
        }
        if (request.getStatus() != PickupStatus.COLLECTED) {
            throw ApiException.conflict("Bike must be marked COLLECTED before marking as delivered.");
        }

        double hubLat = (req != null && req.deliveryLat() != null) ? req.deliveryLat() : 12.9716;
        double hubLng = (req != null && req.deliveryLng() != null) ? req.deliveryLng() : 77.5946;
        String hubAddr = (req != null && req.deliveryHubAddress() != null && !req.deliveryHubAddress().isBlank())
                ? req.deliveryHubAddress().trim()
                : "MG Road Central Hub";

        request.setStatus(PickupStatus.DELIVERED);
        request.setDeliveredAt(LocalDateTime.now());
        request.setDeliveryHubAddress(hubAddr);
        pickupRequestRepository.save(request);

        Bike bike = request.getBike();
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setCurrentLat(hubLat);
        bike.setCurrentLng(hubLng);
        bike.setLastParkedAddress(hubAddr);
        bikeRepository.save(bike);

        trackingService.recordLocation(new TrackLocationRequest(
                bike.getId(),
                null,
                hubLat,
                hubLng,
                TrackingSource.DRIVER_UPDATE
        ));

        return PickupRequestDto.from(request);
    }

    private Driver getDriverEntity(User user) {
        return driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> ApiException.notFound("Driver profile not found for user."));
    }
}

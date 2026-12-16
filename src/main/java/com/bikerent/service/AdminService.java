package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.model.*;
import com.bikerent.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final BikeRepository bikeRepository;
    private final DriverRepository driverRepository;
    private final BookingRepository bookingRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final LocationRecordRepository locationRecordRepository;

    public AdminService(UserRepository userRepository,
                        BikeRepository bikeRepository,
                        DriverRepository driverRepository,
                        BookingRepository bookingRepository,
                        PickupRequestRepository pickupRequestRepository,
                        LocationRecordRepository locationRecordRepository) {
        this.userRepository = userRepository;
        this.bikeRepository = bikeRepository;
        this.driverRepository = driverRepository;
        this.bookingRepository = bookingRepository;
        this.pickupRequestRepository = pickupRequestRepository;
        this.locationRecordRepository = locationRecordRepository;
    }

    public AdminSummaryDto getSummary() {
        return new AdminSummaryDto(
                userRepository.count(),
                userRepository.countByRole(Role.CUSTOMER),
                bikeRepository.count(),
                bikeRepository.countByStatus(BikeStatus.AVAILABLE),
                bikeRepository.countByStatus(BikeStatus.RENTED),
                bikeRepository.countByStatus(BikeStatus.AWAITING_PICKUP),
                bikeRepository.countByStatus(BikeStatus.MAINTENANCE),
                driverRepository.count(),
                bookingRepository.countByStatus(BookingStatus.ACTIVE),
                bookingRepository.countByStatus(BookingStatus.COMPLETED),
                pickupRequestRepository.countByStatus(PickupStatus.PENDING),
                locationRecordRepository.countByInsidePermittedAreaFalse()
        );
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(UserDto::from).toList();
    }

    public List<DriverDto> getAllDrivers() {
        return driverRepository.findAll().stream().map(DriverDto::from).toList();
    }

    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream().map(BookingDto::from).toList();
    }

    public List<PickupRequestDto> getAllPickupRequests() {
        return pickupRequestRepository.findAllByOrderByCreatedAtDesc().stream().map(PickupRequestDto::from).toList();
    }

    public List<BookingDto> getPendingAreaModifications() {
        return bookingRepository.findByAreaModificationStatusOrderByCreatedAtDesc(AreaModStatus.PENDING)
                .stream()
                .map(BookingDto::from)
                .toList();
    }
}

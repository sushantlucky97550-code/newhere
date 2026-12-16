package com.bikerent.repository;

import com.bikerent.model.PickupRequest;
import com.bikerent.model.PickupStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PickupRequestRepository extends JpaRepository<PickupRequest, Long> {
    List<PickupRequest> findByStatusOrderByCreatedAtDesc(PickupStatus status);
    List<PickupRequest> findByDriverIdOrderByCreatedAtDesc(Long driverId);
    List<PickupRequest> findByDriverIdAndStatusInOrderByCreatedAtDesc(Long driverId, List<PickupStatus> statuses);
    Optional<PickupRequest> findByBookingId(Long bookingId);
    long countByStatus(PickupStatus status);
    List<PickupRequest> findAllByOrderByCreatedAtDesc();
}

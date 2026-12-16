package com.bikerent.repository;

import com.bikerent.model.AreaModStatus;
import com.bikerent.model.Booking;
import com.bikerent.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Booking> findByCustomerIdAndStatus(Long customerId, BookingStatus status);
    Optional<Booking> findFirstByBikeIdAndStatus(Long bikeId, BookingStatus status);
    boolean existsByBikeIdAndStatus(Long bikeId, BookingStatus status);
    long countByStatus(BookingStatus status);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByAreaModificationStatusOrderByCreatedAtDesc(AreaModStatus status);
}

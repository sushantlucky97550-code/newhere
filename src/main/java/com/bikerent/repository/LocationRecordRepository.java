package com.bikerent.repository;

import com.bikerent.model.LocationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRecordRepository extends JpaRepository<LocationRecord, Long> {
    List<LocationRecord> findTop30ByBookingIdOrderByRecordedAtDesc(Long bookingId);
    List<LocationRecord> findTop30ByBikeIdOrderByRecordedAtDesc(Long bikeId);
    List<LocationRecord> findByInsidePermittedAreaFalseOrderByRecordedAtDesc();
    long countByInsidePermittedAreaFalse();
}

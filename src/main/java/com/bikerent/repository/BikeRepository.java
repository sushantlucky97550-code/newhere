package com.bikerent.repository;

import com.bikerent.model.Bike;
import com.bikerent.model.BikeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BikeRepository extends JpaRepository<Bike, Long> {
    List<Bike> findByStatus(BikeStatus status);
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
    long countByStatus(BikeStatus status);
}

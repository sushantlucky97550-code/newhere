package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.Bike;
import com.bikerent.model.BikeStatus;
import com.bikerent.model.BookingStatus;
import com.bikerent.repository.BikeRepository;
import com.bikerent.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BikeService {

    private final BikeRepository bikeRepository;
    private final BookingRepository bookingRepository;

    public BikeService(BikeRepository bikeRepository, BookingRepository bookingRepository) {
        this.bikeRepository = bikeRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<BikeDto> listAllBikes(BikeStatus statusFilter) {
        List<Bike> bikes = statusFilter == null
                ? bikeRepository.findAll()
                : bikeRepository.findByStatus(statusFilter);
        return bikes.stream().map(BikeDto::from).toList();
    }

    public BikeDto getBike(Long id) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Motorcycle not found with id: " + id));
        return BikeDto.from(bike);
    }

    @Transactional
    public BikeDto createBike(BikeRequest req) {
        if (bikeRepository.existsByRegistrationNumberIgnoreCase(req.registrationNumber().trim())) {
            throw ApiException.conflict("A motorcycle with registration " + req.registrationNumber() + " already exists.");
        }
        Bike bike = new Bike(
                req.modelName().trim(),
                req.brand().trim(),
                req.registrationNumber().trim().toUpperCase(),
                req.hourlyRate(),
                req.status() != null ? req.status() : BikeStatus.AVAILABLE,
                req.imageUrl() != null && !req.imageUrl().isBlank() ? req.imageUrl().trim() : "/images/bike-sport.svg",
                req.currentLat(),
                req.currentLng(),
                req.lastParkedAddress() != null ? req.lastParkedAddress().trim() : "MG Road Central Hub",
                req.description() != null ? req.description().trim() : "Smart GPS-equipped rental motorcycle",
                req.engineCc() != null ? req.engineCc() : 250,
                req.fuelType() != null && !req.fuelType().isBlank() ? req.fuelType().trim() : "Petrol"
        );
        return BikeDto.from(bikeRepository.save(bike));
    }

    @Transactional
    public BikeDto updateBike(Long id, BikeRequest req) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Motorcycle not found."));
        String reg = req.registrationNumber().trim().toUpperCase();
        if (!bike.getRegistrationNumber().equalsIgnoreCase(reg)
                && bikeRepository.existsByRegistrationNumberIgnoreCase(reg)) {
            throw ApiException.conflict("Registration number already in use.");
        }
        bike.setModelName(req.modelName().trim());
        bike.setBrand(req.brand().trim());
        bike.setRegistrationNumber(reg);
        bike.setHourlyRate(req.hourlyRate());
        if (req.status() != null) {
            if (bookingRepository.existsByBikeIdAndStatus(id, BookingStatus.ACTIVE) && req.status() != BikeStatus.RENTED) {
                throw ApiException.conflict("Cannot override status while bike has an active booking.");
            }
            bike.setStatus(req.status());
        }
        if (req.imageUrl() != null && !req.imageUrl().isBlank()) {
            bike.setImageUrl(req.imageUrl().trim());
        }
        bike.setCurrentLat(req.currentLat());
        bike.setCurrentLng(req.currentLng());
        if (req.lastParkedAddress() != null) bike.setLastParkedAddress(req.lastParkedAddress().trim());
        if (req.description() != null) bike.setDescription(req.description().trim());
        if (req.engineCc() != null) bike.setEngineCc(req.engineCc());
        if (req.fuelType() != null) bike.setFuelType(req.fuelType().trim());
        return BikeDto.from(bikeRepository.save(bike));
    }

    @Transactional
    public BikeDto updateBikeStatus(Long id, BikeStatus newStatus) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Motorcycle not found."));
        if (bookingRepository.existsByBikeIdAndStatus(id, BookingStatus.ACTIVE) && newStatus != BikeStatus.RENTED) {
            throw ApiException.conflict("Cannot change status of a bike with an active rental.");
        }
        bike.setStatus(newStatus);
        return BikeDto.from(bikeRepository.save(bike));
    }

    @Transactional
    public void deleteBike(Long id) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Motorcycle not found."));
        if (bike.getStatus() == BikeStatus.RENTED || bike.getStatus() == BikeStatus.AWAITING_PICKUP) {
            throw ApiException.conflict("Cannot delete a motorcycle that is currently rented or awaiting pickup.");
        }
        if (bookingRepository.existsByBikeIdAndStatus(id, BookingStatus.ACTIVE)) {
            throw ApiException.conflict("Cannot delete a motorcycle with an active booking.");
        }
        bikeRepository.delete(bike);
    }
}

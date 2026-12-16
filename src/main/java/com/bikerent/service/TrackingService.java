package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.*;
import com.bikerent.repository.BikeRepository;
import com.bikerent.repository.BookingRepository;
import com.bikerent.repository.LocationRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrackingService {

    private final LocationRecordRepository locationRecordRepository;
    private final BikeRepository bikeRepository;
    private final BookingRepository bookingRepository;

    public TrackingService(LocationRecordRepository locationRecordRepository,
                           BikeRepository bikeRepository,
                           BookingRepository bookingRepository) {
        this.locationRecordRepository = locationRecordRepository;
        this.bikeRepository = bikeRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public LocationRecordDto recordLocation(TrackLocationRequest req) {
        Bike bike = bikeRepository.findById(req.bikeId())
                .orElseThrow(() -> ApiException.notFound("Bike not found."));

        Booking booking = null;
        if (req.bookingId() != null) {
            booking = bookingRepository.findById(req.bookingId())
                    .orElseThrow(() -> ApiException.notFound("Booking not found."));
        } else {
            booking = bookingRepository.findFirstByBikeIdAndStatus(bike.getId(), BookingStatus.ACTIVE).orElse(null);
        }

        bike.setCurrentLat(req.latitude());
        bike.setCurrentLng(req.longitude());
        bikeRepository.save(bike);

        boolean inside = true;
        String violationMsg = null;
        Double distanceKm = null;

        if (booking != null) {
            distanceKm = GeoUtils.haversineKm(
                    req.latitude(), req.longitude(),
                    booking.getPermittedCenterLat(), booking.getPermittedCenterLng()
            );
            if (distanceKm > booking.getPermittedRadiusKm()) {
                inside = false;
                violationMsg = String.format(
                        "GEOFENCE VIOLATION [%s]: Bike %s moved %.2f km from permitted zone '%s' (limit: %.1f km).",
                        req.trackingSource().name(),
                        bike.getRegistrationNumber(),
                        distanceKm,
                        booking.getPermittedAreaName(),
                        booking.getPermittedRadiusKm()
                );
            }
        }

        LocationRecord record = new LocationRecord();
        record.setBike(bike);
        record.setBooking(booking);
        record.setLatitude(req.latitude());
        record.setLongitude(req.longitude());
        record.setTrackingSource(req.trackingSource());
        record.setInsidePermittedArea(inside);
        record.setViolationMessage(violationMsg);
        record = locationRecordRepository.save(record);

        return LocationRecordDto.from(record, distanceKm);
    }

    public List<LocationRecordDto> getBookingTrack(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> ApiException.notFound("Booking not found."));
        return locationRecordRepository.findTop30ByBookingIdOrderByRecordedAtDesc(bookingId)
                .stream()
                .map(lr -> {
                    double d = GeoUtils.haversineKm(
                            lr.getLatitude(), lr.getLongitude(),
                            booking.getPermittedCenterLat(), booking.getPermittedCenterLng()
                    );
                    return LocationRecordDto.from(lr, d);
                })
                .toList();
    }

    public List<LocationRecordDto> getBikeTrack(Long bikeId) {
        return locationRecordRepository.findTop30ByBikeIdOrderByRecordedAtDesc(bikeId)
                .stream()
                .map(lr -> LocationRecordDto.from(lr, null))
                .toList();
    }

    public List<LocationRecordDto> getViolations() {
        return locationRecordRepository.findByInsidePermittedAreaFalseOrderByRecordedAtDesc()
                .stream()
                .map(lr -> {
                    Double d = null;
                    if (lr.getBooking() != null) {
                        d = GeoUtils.haversineKm(
                                lr.getLatitude(), lr.getLongitude(),
                                lr.getBooking().getPermittedCenterLat(), lr.getBooking().getPermittedCenterLng()
                        );
                    }
                    return LocationRecordDto.from(lr, d);
                })
                .toList();
    }
}

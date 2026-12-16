package com.bikerent.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bike_id", nullable = false)
    private Bike bike;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String permittedAreaName;

    @Column(nullable = false)
    private Double permittedCenterLat;

    @Column(nullable = false)
    private Double permittedCenterLng;

    @Column(nullable = false)
    private Double permittedRadiusKm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AreaModStatus areaModificationStatus = AreaModStatus.NONE;

    private String requestedAreaName;
    private Double requestedCenterLat;
    private Double requestedCenterLng;
    private Double requestedRadiusKm;
    private String areaModificationReason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.ACTIVE;

    @Column(nullable = false)
    private Double totalEstimatedCost;

    private LocalDateTime returnedAt;
    private Double returnLat;
    private Double returnLng;
    private String returnAddress;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Booking() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public Bike getBike() { return bike; }
    public void setBike(Bike bike) { this.bike = bike; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getPermittedAreaName() { return permittedAreaName; }
    public void setPermittedAreaName(String permittedAreaName) { this.permittedAreaName = permittedAreaName; }

    public Double getPermittedCenterLat() { return permittedCenterLat; }
    public void setPermittedCenterLat(Double permittedCenterLat) { this.permittedCenterLat = permittedCenterLat; }

    public Double getPermittedCenterLng() { return permittedCenterLng; }
    public void setPermittedCenterLng(Double permittedCenterLng) { this.permittedCenterLng = permittedCenterLng; }

    public Double getPermittedRadiusKm() { return permittedRadiusKm; }
    public void setPermittedRadiusKm(Double permittedRadiusKm) { this.permittedRadiusKm = permittedRadiusKm; }

    public AreaModStatus getAreaModificationStatus() { return areaModificationStatus; }
    public void setAreaModificationStatus(AreaModStatus areaModificationStatus) { this.areaModificationStatus = areaModificationStatus; }

    public String getRequestedAreaName() { return requestedAreaName; }
    public void setRequestedAreaName(String requestedAreaName) { this.requestedAreaName = requestedAreaName; }

    public Double getRequestedCenterLat() { return requestedCenterLat; }
    public void setRequestedCenterLat(Double requestedCenterLat) { this.requestedCenterLat = requestedCenterLat; }

    public Double getRequestedCenterLng() { return requestedCenterLng; }
    public void setRequestedCenterLng(Double requestedCenterLng) { this.requestedCenterLng = requestedCenterLng; }

    public Double getRequestedRadiusKm() { return requestedRadiusKm; }
    public void setRequestedRadiusKm(Double requestedRadiusKm) { this.requestedRadiusKm = requestedRadiusKm; }

    public String getAreaModificationReason() { return areaModificationReason; }
    public void setAreaModificationReason(String areaModificationReason) { this.areaModificationReason = areaModificationReason; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public Double getTotalEstimatedCost() { return totalEstimatedCost; }
    public void setTotalEstimatedCost(Double totalEstimatedCost) { this.totalEstimatedCost = totalEstimatedCost; }

    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }

    public Double getReturnLat() { return returnLat; }
    public void setReturnLat(Double returnLat) { this.returnLat = returnLat; }

    public Double getReturnLng() { return returnLng; }
    public void setReturnLng(Double returnLng) { this.returnLng = returnLng; }

    public String getReturnAddress() { return returnAddress; }
    public void setReturnAddress(String returnAddress) { this.returnAddress = returnAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

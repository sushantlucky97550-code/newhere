package com.bikerent.model;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String licenseNumber;

    @Column(nullable = false)
    private String vehicleInfo;

    @Column(nullable = false)
    private Double currentLat;

    @Column(nullable = false)
    private Double currentLng;

    @Column(nullable = false)
    private boolean available = true;

    private String activeZone;

    public Driver() {}

    public Driver(User user, String licenseNumber, String vehicleInfo,
                  Double currentLat, Double currentLng, boolean available, String activeZone) {
        this.user = user;
        this.licenseNumber = licenseNumber;
        this.vehicleInfo = vehicleInfo;
        this.currentLat = currentLat;
        this.currentLng = currentLng;
        this.available = available;
        this.activeZone = activeZone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(String vehicleInfo) { this.vehicleInfo = vehicleInfo; }

    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }

    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getActiveZone() { return activeZone; }
    public void setActiveZone(String activeZone) { this.activeZone = activeZone; }
}

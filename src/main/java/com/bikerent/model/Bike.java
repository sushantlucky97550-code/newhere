package com.bikerent.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bikes")
public class Bike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelName;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private Double hourlyRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BikeStatus status = BikeStatus.AVAILABLE;

    private String imageUrl;

    @Column(nullable = false)
    private Double currentLat;

    @Column(nullable = false)
    private Double currentLng;

    private String lastParkedAddress;
    private String description;
    private Integer engineCc;
    private String fuelType;

    public Bike() {}

    public Bike(String modelName, String brand, String registrationNumber, Double hourlyRate,
                BikeStatus status, String imageUrl, Double currentLat, Double currentLng,
                String lastParkedAddress, String description, Integer engineCc, String fuelType) {
        this.modelName = modelName;
        this.brand = brand;
        this.registrationNumber = registrationNumber;
        this.hourlyRate = hourlyRate;
        this.status = status;
        this.imageUrl = imageUrl;
        this.currentLat = currentLat;
        this.currentLng = currentLng;
        this.lastParkedAddress = lastParkedAddress;
        this.description = description;
        this.engineCc = engineCc;
        this.fuelType = fuelType;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }

    public BikeStatus getStatus() { return status; }
    public void setStatus(BikeStatus status) { this.status = status; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }

    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }

    public String getLastParkedAddress() { return lastParkedAddress; }
    public void setLastParkedAddress(String lastParkedAddress) { this.lastParkedAddress = lastParkedAddress; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getEngineCc() { return engineCc; }
    public void setEngineCc(Integer engineCc) { this.engineCc = engineCc; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
}

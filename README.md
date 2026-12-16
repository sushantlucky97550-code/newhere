# BIKERENT — Smart Motorcycle Rental & Tracking Platform

Self-drive smart motorcycle rental, geofenced live tracking, and driver pickup platform built with **Java / Spring Boot**, **Spring Data JPA**, **H2 (with MySQL option)**, **HTML5/CSS3/ES6+**, and **Leaflet.js + OpenStreetMap**.

## Quick Start

1. Build or run with Maven:
   ```powershell
   mvn spring-boot:run
   ```
   Or run the packaged JAR directly:
   ```powershell
   java -jar target\bikerent-1.0.0.jar
   ```
2. Open **http://localhost:8080** in your browser.
3. Optional H2 database console: **http://localhost:8080/h2-console** (`jdbc:h2:file:./data/bikerentdb`, user `sa`, empty password).

## Demo Credentials

| Role | Email | Password |
| :--- | :--- | :--- |
| **Customer** | `customer@bikerent.com` | `cust123` |
| **Customer 2** | `ananya@bikerent.com` | `cust123` |
| **Driver 1** | `driver1@bikerent.com` | `driver123` |
| **Driver 2** | `driver2@bikerent.com` | `driver123` |
| **Admin** | `admin@bikerent.com` | `admin123` |

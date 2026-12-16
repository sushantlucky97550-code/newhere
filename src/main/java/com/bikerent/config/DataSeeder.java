package com.bikerent.config;

import com.bikerent.model.*;
import com.bikerent.repository.BikeRepository;
import com.bikerent.repository.DriverRepository;
import com.bikerent.repository.LocationRecordRepository;
import com.bikerent.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BikeRepository bikeRepository;
    private final DriverRepository driverRepository;
    private final LocationRecordRepository locationRecordRepository;

    public DataSeeder(UserRepository userRepository,
                      BikeRepository bikeRepository,
                      DriverRepository driverRepository,
                      LocationRecordRepository locationRecordRepository) {
        this.userRepository = userRepository;
        this.bikeRepository = bikeRepository;
        this.driverRepository = driverRepository;
        this.locationRecordRepository = locationRecordRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User(
                    "Vikram Rao (Admin)", "admin@bikerent.com", "admin123", "+91-98000-00001", Role.ADMIN
            ));
            userRepository.save(new User(
                    "Aarav Sharma", "customer@bikerent.com", "cust123", "+91-98450-11223", Role.CUSTOMER
            ));
            userRepository.save(new User(
                    "Ananya Nair", "ananya@bikerent.com", "cust123", "+91-98450-44556", Role.CUSTOMER
            ));

            User driverUser1 = userRepository.save(new User(
                    "Rohan Verma", "driver1@bikerent.com", "driver123", "+91-99001-22334", Role.DRIVER
            ));
            User driverUser2 = userRepository.save(new User(
                    "Karthik Gowda", "driver2@bikerent.com", "driver123", "+91-99001-55667", Role.DRIVER
            ));

            driverRepository.save(new Driver(
                    driverUser1, "KA-01-2024-8891", "Tata Ace Pickup #01",
                    12.9755, 77.6066, true, "MG Road & Indiranagar"
            ));
            driverRepository.save(new Driver(
                    driverUser2, "KA-05-2023-4412", "Mahindra Bolero Pickup #04",
                    12.9352, 77.6245, true, "Koramangala & HSR"
            ));
        }

        if (bikeRepository.count() == 0) {
            List<Bike> bikes = List.of(
                    new Bike(
                            "Classic 350", "Royal Enfield", "KA-01-BR-1001", 140.0,
                            BikeStatus.AVAILABLE, "/images/bike-cruiser.svg",
                            12.9716, 77.5946, "MG Road Metro Hub, Bengaluru",
                            "Iconic thumper cruiser ideal for city commutes and weekend highway rides.",
                            349, "Petrol"
                    ),
                    new Bike(
                            "YZF R15 V4", "Yamaha", "KA-03-BR-2045", 175.0,
                            BikeStatus.AVAILABLE, "/images/bike-sport.svg",
                            12.9784, 77.6408, "Indiranagar 100ft Rd Hub",
                            "Aerodynamic supersport machine with VVA engine and traction control.",
                            155, "Petrol"
                    ),
                    new Bike(
                            "Duke 390", "KTM", "KA-05-BR-3902", 220.0,
                            BikeStatus.AVAILABLE, "/images/bike-naked.svg",
                            12.9352, 77.6245, "Koramangala 4th Block Hub",
                            "Corner rocket with quickshifter, TFT dash, and aggressive street posture.",
                            373, "Petrol"
                    ),
                    new Bike(
                            "CB350 RS", "Honda", "KA-04-BR-5110", 150.0,
                            BikeStatus.AVAILABLE, "/images/bike-scrambler.svg",
                            12.9279, 77.5831, "Jayanagar 4th Block Stand",
                            "Refined neo-retro scrambler with assist slipper clutch and LED lighting.",
                            348, "Petrol"
                    ),
                    new Bike(
                            "Apache RTR 200 4V", "TVS", "KA-01-BR-7788", 110.0,
                            BikeStatus.AVAILABLE, "/images/bike-street.svg",
                            12.9121, 77.6446, "HSR Layout Sector 2 Hub",
                            "Nimble urban streetfighter with ride modes and dual-channel ABS.",
                            198, "Petrol"
                    ),
                    new Bike(
                            "Ather 450X Apex", "Ather", "KA-02-EV-9009", 95.0,
                            BikeStatus.AVAILABLE, "/images/bike-electric.svg",
                            12.9698, 77.7499, "Whitefield ITPL Charging Dock",
                            "Zero-emission smart electric two-wheeler with warp acceleration.",
                            0, "Electric"
                    )
            );
            List<Bike> saved = bikeRepository.saveAll(bikes);
            for (Bike bike : saved) {
                LocationRecord lr = new LocationRecord();
                lr.setBike(bike);
                lr.setLatitude(bike.getCurrentLat());
                lr.setLongitude(bike.getCurrentLng());
                lr.setTrackingSource(TrackingSource.SIMULATED_GPS);
                lr.setInsidePermittedArea(true);
                locationRecordRepository.save(lr);
            }
        }
    }
}

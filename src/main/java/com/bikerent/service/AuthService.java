package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.Driver;
import com.bikerent.model.Role;
import com.bikerent.model.User;
import com.bikerent.repository.DriverRepository;
import com.bikerent.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final Map<String, Long> tokenStore = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, DriverRepository driverRepository) {
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw ApiException.conflict("An account with this email already exists.");
        }

        Role targetRole = req.role() == null ? Role.CUSTOMER : req.role();
        if (targetRole == Role.ADMIN) {
            throw ApiException.forbidden("Admin accounts cannot be self-registered.");
        }

        User user = new User(
                req.name().trim(),
                req.email().trim().toLowerCase(),
                req.password(),
                req.phone().trim(),
                targetRole
        );
        user = userRepository.save(user);

        DriverDto driverDto = null;
        if (targetRole == Role.DRIVER) {
            String license = (req.licenseNumber() != null && !req.licenseNumber().isBlank())
                    ? req.licenseNumber().trim()
                    : "KA-DL-" + (1000 + user.getId());
            String vehicle = (req.vehicleInfo() != null && !req.vehicleInfo().isBlank())
                    ? req.vehicleInfo().trim()
                    : "Pickup Van / Utility Scooter";
            String zone = (req.activeZone() != null && !req.activeZone().isBlank())
                    ? req.activeZone().trim()
                    : "Central City";
            Driver driver = new Driver(user, license, vehicle, 12.9716, 77.5946, true, zone);
            driver = driverRepository.save(driver);
            driverDto = DriverDto.from(driver);
        }

        String token = issueToken(user);
        return new AuthResponse(token, UserDto.from(user), driverDto);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password."));

        if (!user.getPassword().equals(req.password())) {
            throw ApiException.unauthorized("Invalid email or password.");
        }

        DriverDto driverDto = null;
        if (user.getRole() == Role.DRIVER) {
            driverDto = driverRepository.findByUserId(user.getId())
                    .map(DriverDto::from)
                    .orElse(null);
        }

        String token = issueToken(user);
        return new AuthResponse(token, UserDto.from(user), driverDto);
    }

    public void logout(String token) {
        if (token != null) {
            tokenStore.remove(extractToken(token));
        }
    }

    public User requireUser(String rawToken, Role... allowedRoles) {
        String token = extractToken(rawToken);
        if (token == null || token.isBlank()) {
            throw ApiException.unauthorized("Authentication required. Please log in.");
        }
        Long userId = tokenStore.get(token);
        if (userId == null) {
            throw ApiException.unauthorized("Session expired or invalid. Please log in again.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User account not found."));

        if (allowedRoles != null && allowedRoles.length > 0) {
            boolean permitted = Arrays.asList(allowedRoles).contains(user.getRole());
            if (!permitted) {
                throw ApiException.forbidden("Access denied for role: " + user.getRole());
            }
        }
        return user;
    }

    public AuthResponse getSession(String rawToken) {
        User user = requireUser(rawToken);
        DriverDto driverDto = user.getRole() == Role.DRIVER
                ? driverRepository.findByUserId(user.getId()).map(DriverDto::from).orElse(null)
                : null;
        return new AuthResponse(extractToken(rawToken), UserDto.from(user), driverDto);
    }

    private String issueToken(User user) {
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, user.getId());
        return token;
    }

    private String extractToken(String header) {
        if (header == null) return null;
        String trimmed = header.trim();
        if (trimmed.toLowerCase().startsWith("bearer ")) {
            return trimmed.substring(7).trim();
        }
        return trimmed;
    }
}

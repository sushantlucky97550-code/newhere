package com.bikerent.service;

import com.bikerent.dto.ApiDtos.*;
import com.bikerent.exception.ApiException;
import com.bikerent.model.Driver;
import com.bikerent.model.Role;
import com.bikerent.model.User;
import com.bikerent.repository.DriverRepository;
import com.bikerent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final byte[] secretKey;
    private final long ttlSeconds;
    private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    public AuthService(
            UserRepository userRepository,
            DriverRepository driverRepository,
            @Value("${bikerent.auth.secret:bikerent-dev-secret-change-in-production-2026}") String secret,
            @Value("${bikerent.auth.ttl-hours:168}") long ttlHours) {
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlHours * 3600L;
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
        String extracted = extractToken(token);
        if (extracted != null && !extracted.isBlank()) {
            revokedTokens.add(extracted);
        }
    }

    public User requireUser(String rawToken, Role... allowedRoles) {
        String token = extractToken(rawToken);
        if (token == null || token.isBlank()) {
            throw ApiException.unauthorized("Authentication required. Please log in.");
        }
        if (revokedTokens.contains(token)) {
            throw ApiException.unauthorized("Session logged out. Please log in again.");
        }

        Long userId = verifyTokenAndExtractUserId(token);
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
        long exp = Instant.now().getEpochSecond() + ttlSeconds;
        String payload = user.getId() + ":" + user.getRole().name() + ":" + exp;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    private Long verifyTokenAndExtractUserId(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            throw ApiException.unauthorized("Invalid session token. Please log in again.");
        }
        String expectedSig = sign(parts[0]);
        if (!MessageDigest.isEqual(expectedSig.getBytes(StandardCharsets.UTF_8), parts[1].getBytes(StandardCharsets.UTF_8))) {
            throw ApiException.unauthorized("Invalid token signature. Please log in again.");
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] fields = decoded.split(":");
            if (fields.length != 3) {
                throw ApiException.unauthorized("Malformed session token.");
            }
            long userId = Long.parseLong(fields[0]);
            long exp = Long.parseLong(fields[2]);
            if (Instant.now().getEpochSecond() > exp) {
                throw ApiException.unauthorized("Session expired. Please log in again.");
            }
            return userId;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.unauthorized("Corrupted session token. Please log in again.");
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign auth token", e);
        }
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

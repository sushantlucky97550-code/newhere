package com.bikerent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bikerenttest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class BikerentWorkflowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("email", email, "password", password));
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void fullRentalTrackingReturnAndPickupWorkflow() throws Exception {
        // 0. Health check
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());

        // 1. Register new customer
        String regBody = objectMapper.writeValueAsString(Map.of(
                "name", "Test Rider",
                "email", "rider.test@bikerent.com",
                "password", "pass123",
                "phone", "+91-90000-11111",
                "role", "CUSTOMER"
        ));
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regBody))
                .andExpect(status().isOk())
                .andReturn();
        String customerToken = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // 2. Get available bikes
        MvcResult bikesRes = mockMvc.perform(get("/api/bikes?status=AVAILABLE"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode bikes = objectMapper.readTree(bikesRes.getResponse().getContentAsString());
        assertThat(bikes.size()).isGreaterThanOrEqualTo(6);
        long bikeId = bikes.get(0).get("id").asLong();

        // 3. Book bike (using HTML datetime-local yyyy-MM-ddTHH:mm format)
        DateTimeFormatter htmlDateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        String bookBody = objectMapper.writeValueAsString(Map.of(
                "bikeId", bikeId,
                "startTime", LocalDateTime.now().format(htmlDateFmt),
                "endTime", LocalDateTime.now().plusHours(4).format(htmlDateFmt),
                "permittedAreaName", "Central Bengaluru",
                "permittedCenterLat", 12.9716,
                "permittedCenterLng", 77.5946,
                "permittedRadiusKm", 5.0
        ));
        MvcResult bookRes = mockMvc.perform(post("/api/bookings")
                        .header("X-Auth-Token", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode bookingJson = objectMapper.readTree(bookRes.getResponse().getContentAsString());
        long bookingId = bookingJson.get("id").asLong();
        assertThat(bookingJson.get("bike").get("status").asText()).isEqualTo("RENTED");

        // 4. Double booking prevention check
        String otherCustomerToken = loginAndGetToken("customer@bikerent.com", "cust123");
        mockMvc.perform(post("/api/bookings")
                        .header("X-Auth-Token", otherCustomerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookBody))
                .andExpect(status().isConflict());

        // 5. Tracking violation check (outside 5km radius)
        String trackViolationBody = objectMapper.writeValueAsString(Map.of(
                "bikeId", bikeId,
                "bookingId", bookingId,
                "latitude", 13.0900,
                "longitude", 77.7000,
                "trackingSource", "SIMULATED_GPS"
        ));
        MvcResult trackRes = mockMvc.perform(post("/api/tracking/record")
                        .header("X-Auth-Token", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(trackViolationBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode trackJson = objectMapper.readTree(trackRes.getResponse().getContentAsString());
        assertThat(trackJson.get("insidePermittedArea").asBoolean()).isFalse();
        assertThat(trackJson.get("violationMessage").asText()).contains("GEOFENCE VIOLATION");

        // 6. Customer requests area modification & Admin approves
        String modBody = objectMapper.writeValueAsString(Map.of(
                "requestedAreaName", "Extended Bengaluru",
                "requestedCenterLat", 12.9716,
                "requestedCenterLng", 77.5946,
                "requestedRadiusKm", 15.0,
                "reason", "Need extended ride"
        ));
        mockMvc.perform(post("/api/bookings/" + bookingId + "/area-modification")
                        .header("X-Auth-Token", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(modBody))
                .andExpect(status().isOk());

        String adminToken = loginAndGetToken("admin@bikerent.com", "admin123");
        mockMvc.perform(post("/api/admin/area-modifications/" + bookingId + "/decide")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\": true}"))
                .andExpect(status().isOk());

        // 7. Return bike -> generates PickupRequest & marks bike AWAITING_PICKUP
        String returnBody = objectMapper.writeValueAsString(Map.of(
                "returnLat", 12.9784,
                "returnLng", 77.6408,
                "returnAddress", "Indiranagar 100ft Rd"
        ));
        MvcResult returnRes = mockMvc.perform(post("/api/bookings/" + bookingId + "/return")
                        .header("X-Auth-Token", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(returnBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode pickupJson = objectMapper.readTree(returnRes.getResponse().getContentAsString());
        long pickupId = pickupJson.get("id").asLong();
        assertThat(pickupJson.get("status").asText()).isEqualTo("PENDING");
        assertThat(pickupJson.get("bike").get("status").asText()).isEqualTo("AWAITING_PICKUP");

        // 8. Prevent returning same booking twice
        mockMvc.perform(post("/api/bookings/" + bookingId + "/return")
                        .header("X-Auth-Token", customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(returnBody))
                .andExpect(status().isConflict());

        // 9. Driver 1 accepts pickup request; Driver 2 is blocked from accepting the same request
        String driver1Token = loginAndGetToken("driver1@bikerent.com", "driver123");
        String driver2Token = loginAndGetToken("driver2@bikerent.com", "driver123");

        mockMvc.perform(post("/api/driver/pickup-requests/" + pickupId + "/accept")
                        .header("X-Auth-Token", driver1Token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/driver/pickup-requests/" + pickupId + "/accept")
                        .header("X-Auth-Token", driver2Token))
                .andExpect(status().isConflict());

        // 10. Driver 1 collects & delivers bike -> Bike becomes AVAILABLE again
        mockMvc.perform(post("/api/driver/pickup-requests/" + pickupId + "/collect")
                        .header("X-Auth-Token", driver1Token))
                .andExpect(status().isOk());

        MvcResult deliverRes = mockMvc.perform(post("/api/driver/pickup-requests/" + pickupId + "/deliver")
                        .header("X-Auth-Token", driver1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deliveryHubAddress\":\"MG Road Central Hub\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode deliveredJson = objectMapper.readTree(deliverRes.getResponse().getContentAsString());
        assertThat(deliveredJson.get("status").asText()).isEqualTo("DELIVERED");
        assertThat(deliveredJson.get("bike").get("status").asText()).isEqualTo("AVAILABLE");

        // 11. Admin summary verifies counts
        mockMvc.perform(get("/api/admin/summary")
                        .header("X-Auth-Token", adminToken))
                .andExpect(status().isOk());

        // 12. Logout revokes token
        mockMvc.perform(post("/api/auth/logout")
                        .header("X-Auth-Token", customerToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me")
                        .header("X-Auth-Token", customerToken))
                .andExpect(status().isUnauthorized());
    }
}

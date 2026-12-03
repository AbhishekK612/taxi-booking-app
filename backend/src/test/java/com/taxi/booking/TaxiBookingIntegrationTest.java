package com.taxi.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxi.booking.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TaxiBookingApplication.class)
@AutoConfigureMockMvc
@Transactional
class TaxiBookingIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired DataSource dataSource;

    @Test
    void healthEndpointReturnsOk() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk());
    }

    @Test
    void databaseConnectionIsAvailable() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
        }
    }

    @Test
    void registerLoginAndPasswordHashWork() throws Exception {
        String register = """
            {"name":"Alex Rider","email":"alex@example.com","phone":"+15550001111","password":"strongpass123"}
            """;

        String response = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(register))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        assertThat(json.get("token").asText()).isNotBlank();
        assertThat(json.get("user").get("email").asText()).isEqualTo("alex@example.com");

        var user = users.findByEmailIgnoreCase("alex@example.com").orElseThrow();
        assertThat(user.getPasswordHash()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("strongpass123", user.getPasswordHash())).isTrue();
        assertThat(user.getPasswordHash()).doesNotContain("strongpass123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"alex@example.com\",\"password\":\"strongpass123\"}"))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"alex@example.com\",\"password\":\"wrong-password\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidRegistrationIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void bookingCreationAndNotFoundWork() throws Exception {
        var registered = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Sam Booker\",\"email\":\"sam@example.com\",\"password\":\"strongpass123\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        long userId = objectMapper.readTree(registered).get("user").get("id").asLong();
        String body = objectMapper.writeValueAsString(java.util.Map.of(
            "pickupLocation", "Central Station",
            "dropoffLocation", "Airport Terminal 1",
            "pickupTime", Instant.now().plusSeconds(3600).toString()));

        String bookingResponse = mockMvc.perform(post("/api/bookings")
                .header("Authorization", "Bearer " + objectMapper.readTree(registered).get("token").asText())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        JsonNode booking = objectMapper.readTree(bookingResponse);
        assertThat(booking.get("userId").asLong()).isEqualTo(userId);

        var secondRegistered = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Cross User\",\"email\":\"cross@example.com\",\"password\":\"strongpass123\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        mockMvc.perform(get("/api/bookings/" + booking.get("id").asLong())
                .header("Authorization", "Bearer " + objectMapper.readTree(secondRegistered).get("token").asText()))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/bookings/999999")
                .header("Authorization", "Bearer " + objectMapper.readTree(registered).get("token").asText()))
            .andExpect(status().isNotFound());
    }
}

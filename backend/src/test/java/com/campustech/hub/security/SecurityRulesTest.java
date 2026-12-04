package com.campustech.hub.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests authentication and role-based access rules.
@SpringBootTest
@AutoConfigureMockMvc
// Activates the test configuration profile.
@ActiveProfiles("test")
public class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc; // Injects MockMvc to simulate HTTP requests.

    // Checks that unauthenticated requests return HTTP 401.
    @Test
    public void shouldReturn401WithoutAuthentication()  throws Exception {
        // Sends a GET request without a JWT and expects a 401 response.
        mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
    }

    // Checks that users cannot create workshops.
    @Test
    @WithMockUser(roles = "USER")
    public void shouldReturn403WhenUserCreatesWorkshop() throws Exception {

        // Creates valid workshop data for the test.
        String workshopJson = """
            {
                "title": "Spring Boot Workshop",
                "description": "Workshop for automated tests",
                "mentor": "Test Mentor",
                "category": "Programming",
                "startsAt": "%s",
                "maxCapacity": 20
            }
            """.formatted(LocalDateTime.now().plusDays(1));

        // Sends a POST request as a USER and expects a 403 response.
        mockMvc.perform(post("/api/workshops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workshopJson))
                .andExpect(status().isForbidden());
    }

    // Checks that administrators cannot enroll in workshops.
    @Test
    @WithMockUser(roles = "ADMIN")
    public void shouldReturn403WhenAdminEnrollsInWorkshop()  throws Exception {
        // Sends a POST request as an ADMIN and expects a 403 response.
        mockMvc.perform(post("/api/workshops/1/enroll")).andExpect(status().isForbidden());
    }
}

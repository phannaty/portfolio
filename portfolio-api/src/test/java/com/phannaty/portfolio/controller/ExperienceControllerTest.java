package com.phannaty.portfolio.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "admin.seed-password=test-only-password")
@AutoConfigureMockMvc
@DisplayName("Experience Controller")
class ExperienceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─── Public GET routes (no JWT needed) ───────────────────────────────────

    @Test
    @DisplayName("GET /api/v1/experiences → 200 with array of experiences")
    void getAll_returnsListOfExperiences() throws Exception {
        mockMvc.perform(get("/api/v1/experiences"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].company").exists())
            .andExpect(jsonPath("$[0].role").exists());
    }

    @Test
    @DisplayName("GET /api/v1/experiences/1 → 200 with single experience")
    void getById_withValidId_returnsExperience() throws Exception {
        mockMvc.perform(get("/api/v1/experiences/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.company").value("HH Bank (Cambodia) Plc."));
    }

    @Test
    @DisplayName("GET /api/v1/experiences/9999 → 404 when not found")
    void getById_withMissingId_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/experiences/9999"))
            .andExpect(status().isNotFound());
    }

    // ─── Protected routes require JWT ─────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/v1/experiences/1 → 401 without JWT token")
    void delete_withoutToken_returnsUnauthorized() throws Exception {
        // No Authorization header — should be rejected by JwtAuthenticationFilter
        // Laravel equivalent: $this->deleteJson('/api/v1/experiences/1')->assertStatus(401)
        mockMvc.perform(delete("/api/v1/experiences/1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST + DELETE with JWT → full create-then-delete flow")
    void createAndDelete_withJwt_returns204() throws Exception {
        // Step 1: Login to get a JWT token
        // Laravel: $token = $this->postJson('/api/v1/auth/login', [...])->json('token')
        String loginBody = """
                {"username": "admin", "password": "test-only-password"}
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody))
            .andExpect(status().isOk())
            .andReturn();

        // Parse token from JSON response
        String responseJson = loginResult.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(responseJson);
        String token = json.get("token").asText();

        // Step 2: Create a new experience (POST with JWT)
        String createBody = """
                {
                  "company": "Test Company",
                  "role": "Test Developer",
                  "periodStart": "January 2025",
                  "periodEnd": "Present",
                  "current": true,
                  "sortOrder": 99,
                  "responsibilities": ["Build things", "Break things"]
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/experiences")
                .header("Authorization", "Bearer " + token)  // attach JWT
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())                  // 201
            .andExpect(jsonPath("$.id").exists())
            .andReturn();

        // Parse the new ID so we delete exactly what we just created
        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long newId = created.get("id").asLong();

        // Step 3: Delete the newly created experience (DELETE with JWT)
        // Laravel: $this->deleteJson('/api/v1/experiences/' . $id, [], $headers)->assertNoContent()
        mockMvc.perform(delete("/api/v1/experiences/" + newId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());               // 204

        // Step 4: Verify it's gone
        mockMvc.perform(get("/api/v1/experiences/" + newId))
            .andExpect(status().isNotFound());                // 404
    }
}

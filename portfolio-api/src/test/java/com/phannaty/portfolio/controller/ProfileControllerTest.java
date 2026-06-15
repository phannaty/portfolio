package com.phannaty.portfolio.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test — loads the full Spring Boot application context.
 * Flyway runs, DataSeeder runs, Security is active.
 *
 * Laravel equivalent:
 *   class ProfileControllerTest extends TestCase {
 *       public function test_profile_returns_ok() {
 *           $this->getJson('/api/v1/profile')->assertStatus(200);
 *       }
 *   }
 *
 * @SpringBootTest       → boots the full app (real DB, security, everything)
 * @AutoConfigureMockMvc → injects MockMvc so we can send fake HTTP requests
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Profile Controller")
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/profile → 200 with correct profile data")
    void getProfile_returnsOkWithProfileData() throws Exception {

        mockMvc.perform(get("/api/v1/profile"))          // send GET request
            .andExpect(status().isOk())                  // assert HTTP 200
            .andExpect(content().contentType("application/json")) // assert JSON response
            .andExpect(jsonPath("$.name").value("Phanna Ty"))
            .andExpect(jsonPath("$.title").value("Full-stack Developer"))
            .andExpect(jsonPath("$.email").value("phanna.ty@hotmail.com"))
            .andExpect(jsonPath("$.openToWork").isArray())
            .andExpect(jsonPath("$.openToWork[0]").value("Fintech"));

        // jsonPath("$.name") → navigates the JSON like: response.body.name
        // Laravel equivalent: ->assertJsonPath('name', 'Phanna Ty')
    }

    @Test
    @DisplayName("GET /api/v1/profile → no Authorization header needed (public route)")
    void getProfile_isPublicRoute_noAuthRequired() throws Exception {

        // No Authorization header — public GET routes should not require JWT
        mockMvc.perform(get("/api/v1/profile"))
            .andExpect(status().isOk());  // 200, not 401
    }
}

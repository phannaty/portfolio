package com.phannaty.portfolio.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "admin.seed-password=test-only-password")
@AutoConfigureMockMvc
@DisplayName("Auth Controller")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/v1/auth/login → 200 with JWT token on valid credentials")
    void login_withValidCredentials_returnsToken() throws Exception {

        String body = """
                {"username": "admin", "password": "test-only-password"}
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())         // token exists
            .andExpect(jsonPath("$.token").isString())           // it's a string
            .andExpect(jsonPath("$.type").value("Bearer"))       // type is "Bearer"
            .andExpect(jsonPath("$.username").value("admin"));   // username echoed back
    }

    @Test
    @DisplayName("POST /api/v1/auth/login → 401 on wrong password")
    void login_withWrongPassword_returnsUnauthorized() throws Exception {

        String body = """
                {"username": "admin", "password": "wrongpassword"}
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized())                // 401
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.error").value("Invalid username or password"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login → 401 on unknown username")
    void login_withUnknownUsername_returnsUnauthorized() throws Exception {

        String body = """
                {"username": "notexist", "password": "anything"}
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login → 422 on blank fields")
    void login_withBlankFields_returnsValidationError() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnprocessableEntity())         // 422
            .andExpect(jsonPath("$.fields.username").exists())
            .andExpect(jsonPath("$.fields.password").exists());
    }
}

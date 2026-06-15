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

/**
 * Tests for POST /api/v1/contact — covers valid requests, validation failures.
 *
 * Laravel equivalent:
 *   $this->postJson('/api/v1/contact', ['name' => 'John', ...])
 *        ->assertStatus(201)
 *        ->assertJsonPath('success', true);
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Contact Controller")
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ─── Valid request ──────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/contact → 201 with valid body")
    void sendContact_withValidBody_returnsCreated() throws Exception {

        String body = """
                {
                  "name": "John Doe",
                  "email": "john@example.com",
                  "message": "Hi Phanna, I would love to discuss a fintech role with you!"
                }
                """;

        // Text blocks (""") are Java 15+ — like PHP heredoc
        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())               // 201
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Thank you, John Doe! Your message has been received."));
    }

    // ─── Validation failures ────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/v1/contact → 422 when email is invalid")
    void sendContact_withInvalidEmail_returnsUnprocessableEntity() throws Exception {

        String body = """
                {
                  "name": "John",
                  "email": "not-an-email",
                  "message": "This is a valid length message for testing purposes."
                }
                """;

        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity())   // 422
            .andExpect(jsonPath("$.status").value(422))
            .andExpect(jsonPath("$.error").value("Validation failed"))
            .andExpect(jsonPath("$.fields.email").value("Email must be a valid email address"));
    }

    @Test
    @DisplayName("POST /api/v1/contact → 422 when message is too short")
    void sendContact_withShortMessage_returnsUnprocessableEntity() throws Exception {

        String body = """
                {
                  "name": "John",
                  "email": "john@example.com",
                  "message": "Hi"
                }
                """;

        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.fields.message")
                .value("Message must be between 10 and 2000 characters"));
    }

    @Test
    @DisplayName("POST /api/v1/contact → 422 when all fields missing")
    void sendContact_withEmptyBody_returnsAllFieldErrors() throws Exception {

        mockMvc.perform(post("/api/v1/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.fields.name").exists())
            .andExpect(jsonPath("$.fields.email").exists())
            .andExpect(jsonPath("$.fields.message").exists());
    }
}

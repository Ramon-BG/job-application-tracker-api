package dev.ramonbianco.jobtracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRegisterAndReturnJwtToken() throws Exception {
        String body = objectMapper.writeValueAsString(new RegisterPayload("Ramon Bianco", "ramon.register@example.com", "senha12345"));

        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("ramon.register@example.com"));
    }

    @Test
    void shouldRejectRegisterWithDuplicateEmail() throws Exception {
        String body = objectMapper.writeValueAsString(new RegisterPayload("Ramon", "duplicado@example.com", "senha12345"));

        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldLoginWithValidCredentialsAfterRegistering() throws Exception {
        String registerBody = objectMapper.writeValueAsString(
                new RegisterPayload("Ramon", "login.test@example.com", "senha12345"));
        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = objectMapper.writeValueAsString(new LoginPayload("login.test@example.com", "senha12345"));
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void shouldRejectLoginWithWrongPassword() throws Exception {
        String registerBody = objectMapper.writeValueAsString(
                new RegisterPayload("Ramon", "wrongpass@example.com", "senhaCorreta1"));
        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(registerBody))
                .andExpect(status().isCreated());

        String loginBody = objectMapper.writeValueAsString(new LoginPayload("wrongpass@example.com", "senhaErrada1"));
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(loginBody))
                .andExpect(status().isUnauthorized());
    }

    private record RegisterPayload(String name, String email, String password) {
    }

    private record LoginPayload(String email, String password) {
    }
}

package dev.ramonbianco.jobtracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JobApplicationFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    @BeforeEach
    void registerAndAuthenticate() throws Exception {
        String email = "flow." + System.nanoTime() + "@example.com";
        String registerBody = objectMapper.writeValueAsString(new RegisterPayload("Ramon", email, "senha12345"));

        MvcResult result = mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(registerBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        authToken = "Bearer " + json.get("token").asText();
    }

    @Test
    void shouldRejectRequestsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCreateListAndTransitionApplicationStatus() throws Exception {
        String createBody = objectMapper.writeValueAsString(new ApplicationPayload(
                "Nubank", "Desenvolvedor Backend Júnior", "https://nubank.com.br/vaga", "LinkedIn", "2026-08-01"));

        MvcResult createResult = mockMvc.perform(post("/api/applications")
                        .header("Authorization", authToken)
                        .contentType(APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andExpect(jsonPath("$.companyName").value("Nubank"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long applicationId = created.get("id").asLong();

        mockMvc.perform(get("/api/applications").header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        String statusUpdateBody = objectMapper.writeValueAsString(
                new StatusPayload("INTERVIEW", "Entrevista técnica agendada"));

        mockMvc.perform(post("/api/applications/" + applicationId + "/status")
                        .header("Authorization", authToken)
                        .contentType(APPLICATION_JSON)
                        .content(statusUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        mockMvc.perform(get("/api/applications/" + applicationId + "/history").header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].status").value("INTERVIEW"));

        MvcResult statsResult = mockMvc.perform(get("/api/stats/summary").header("Authorization", authToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode stats = objectMapper.readTree(statsResult.getResponse().getContentAsString());
        assertThat(stats.get("totalApplications").asLong()).isEqualTo(1L);
        assertThat(stats.get("interviewRate").asDouble()).isEqualTo(100.0);
    }

    @Test
    void shouldReturnNotFoundForApplicationOwnedByAnotherUser() throws Exception {
        String createBody = objectMapper.writeValueAsString(new ApplicationPayload(
                "Itaú", "Analista de Sistemas", null, null, "2026-08-05"));

        MvcResult createResult = mockMvc.perform(post("/api/applications")
                        .header("Authorization", authToken)
                        .contentType(APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long applicationId = created.get("id").asLong();

        String otherEmail = "other." + System.nanoTime() + "@example.com";
        String registerBody = objectMapper.writeValueAsString(new RegisterPayload("Outro", otherEmail, "senha12345"));
        MvcResult otherResult = mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(registerBody))
                .andReturn();
        JsonNode otherJson = objectMapper.readTree(otherResult.getResponse().getContentAsString());
        String otherToken = "Bearer " + otherJson.get("token").asText();

        mockMvc.perform(get("/api/applications/" + applicationId).header("Authorization", otherToken))
                .andExpect(status().isNotFound());
    }

    private record RegisterPayload(String name, String email, String password) {
    }

    private record ApplicationPayload(String companyName, String position, String jobUrl, String source, String appliedDate) {
    }

    private record StatusPayload(String status, String notes) {
    }
}

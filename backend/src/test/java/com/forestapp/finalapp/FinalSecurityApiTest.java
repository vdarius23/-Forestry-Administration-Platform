package com.forestapp.finalapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest(
    classes = FinalApplication.class,
    properties = {
      "server.ssl.enabled=false",
      "app.auth.idle-timeout-ms=700",
      "app.auth.challenge-timeout-ms=30000",
      "app.auth.recovery-timeout-ms=30000",
      "app.auth.expose-demo-codes=true"
    })
@AutoConfigureMockMvc
@ActiveProfiles({"test", "final"})
class FinalSecurityApiTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void registerCreatesRoleScopedUser() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Ana Registered\",\"email\":\"ana.registered@forestapp.ro\",\"password\":\"ForestPass2026!\",\"securityPhrase\":\"ana-secure-phrase\",\"role\":\"CONTRACTOR\",\"inviteCode\":\"FOREST-CONTRACTOR-2026\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("ana.registered@forestapp.ro"))
        .andExpect(jsonPath("$.role").value("CONTRACTOR"))
        .andExpect(jsonPath("$.accessRoles[0]").value("USER"))
        .andExpect(jsonPath("$.permissions[0]").value("ACCESS_GLOBAL_CHAT"));
  }

  @Test
  void threeStepLoginReturnsSecureSessionForAllRoles() throws Exception {
    JsonNode contractorSession = login("contractor@forestapp.ro", "Password123!", "pine-ridge-echo");
    JsonNode ocolSession = login("ocol@forestapp.ro", "Password123!", "district-cedar-watch");
    JsonNode authoritySession = login("authority@forestapp.ro", "Password123!", "oversight-fir-signal");

    assertThat(contractorSession.get("role").asText()).isEqualTo("CONTRACTOR");
    assertThat(ocolSession.get("role").asText()).isEqualTo("OCOL");
    assertThat(authoritySession.get("role").asText()).isEqualTo("AUTHORITY");
  }

  @Test
  void sessionEndpointRejectsInactiveSessions() throws Exception {
    JsonNode session = login("contractor@forestapp.ro", "Password123!", "pine-ridge-echo");
    String token = session.get("token").asText();

    Thread.sleep(900);

    mockMvc
        .perform(get("/api/auth/session").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized())
        .andExpect(
            jsonPath("$.message").value("Your secure session expired because of inactivity."));
  }

  @Test
  void passwordRecoveryAllowsNewPasswordLogin() throws Exception {
    MvcResult startRecovery =
        mockMvc
            .perform(
                post("/api/auth/password-recovery/request")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"email\":\"contractor@forestapp.ro\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.recoveryId").isNotEmpty())
            .andExpect(jsonPath("$.demoRecoveryCode").isNotEmpty())
            .andReturn();

    JsonNode recovery = objectMapper.readTree(startRecovery.getResponse().getContentAsString());

    mockMvc
        .perform(
            post("/api/auth/password-recovery/reset")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    String.format(
                        "{\"recoveryId\":\"%s\",\"recoveryCode\":\"%s\",\"securityPhrase\":\"pine-ridge-echo\",\"newPassword\":\"RecoveredPass2026!\"}",
                        recovery.get("recoveryId").asText(),
                        recovery.get("demoRecoveryCode").asText())))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.message").value("Password updated. Sign in again with the new credentials."));

    JsonNode session = login("contractor@forestapp.ro", "RecoveredPass2026!", "pine-ridge-echo");
    assertThat(session.get("token").asText()).isNotBlank();
  }

  @Test
  void simulationControlRequiresAuthorityPermissions() throws Exception {
    JsonNode contractorSession = login("contractor@forestapp.ro", "Password123!", "pine-ridge-echo");
    JsonNode authoritySession = login("authority@forestapp.ro", "Password123!", "oversight-fir-signal");

    mockMvc
        .perform(
            post("/api/simulation/requests/start")
                .header("Authorization", "Bearer " + contractorSession.get("token").asText())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchSize\":1,\"intervalMs\":2000}"))
        .andExpect(status().isForbidden())
        .andExpect(
            jsonPath("$.message")
                .value("Only authority users can start the fake request generator."));

    mockMvc
        .perform(
            post("/api/simulation/requests/start")
                .header("Authorization", "Bearer " + authoritySession.get("token").asText())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchSize\":1,\"intervalMs\":2000}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.running").value(true));

    mockMvc
        .perform(
            post("/api/simulation/requests/stop")
                .header("Authorization", "Bearer " + authoritySession.get("token").asText()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.running").value(false));
  }

  @Test
  void ocolCanScheduleMarkingVisitsUsingBrowserLocalDateTimeInput() throws Exception {
    JsonNode ocolSession = login("ocol@forestapp.ro", "Password123!", "district-cedar-watch");

    mockMvc
        .perform(
            post("/api/marking-visits")
                .header("Authorization", "Bearer " + ocolSession.get("token").asText())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"requestId\":1,\"scheduledAt\":\"2026-05-29T09:30\",\"status\":\"SCHEDULED\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.requestId").value(1))
        .andExpect(jsonPath("$.status").value("SCHEDULED"))
        .andExpect(jsonPath("$.scheduledAt").exists());
  }

  private JsonNode login(String email, String password, String securityPhrase) throws Exception {
    MvcResult startResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        String.format(
                            "{\"email\":\"%s\",\"password\":\"%s\"}", email, password)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.challengeId").isNotEmpty())
            .andExpect(jsonPath("$.demoOneTimeCode").isNotEmpty())
            .andReturn();

    JsonNode challenge = objectMapper.readTree(startResult.getResponse().getContentAsString());

    MvcResult verifyResult =
        mockMvc
            .perform(
                post("/api/auth/login/verify")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        String.format(
                            "{\"challengeId\":\"%s\",\"oneTimeCode\":\"%s\",\"securityPhrase\":\"%s\"}",
                            challenge.get("challengeId").asText(),
                            challenge.get("demoOneTimeCode").asText(),
                            securityPhrase)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn();

    return objectMapper.readTree(verifyResult.getResponse().getContentAsString());
  }
}

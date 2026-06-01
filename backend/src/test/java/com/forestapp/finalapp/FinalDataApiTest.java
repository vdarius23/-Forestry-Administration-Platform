package com.forestapp.finalapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;
import org.hamcrest.Matchers;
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
    properties = {"server.ssl.enabled=false", "app.auth.expose-demo-codes=true"})
@AutoConfigureMockMvc
@ActiveProfiles({"test", "final"})
class FinalDataApiTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void loginIncludesPersistedAccessRolesAndPermissions() throws Exception {
    JsonNode session =
        login("authority@forestapp.ro", "Password123!", "oversight-fir-signal");

    assertThat(session.get("role").asText()).isEqualTo("AUTHORITY");
    assertThat(textValues(session.get("accessRoles"))).contains("ADMIN");
    assertThat(textValues(session.get("permissions")))
        .contains("MANAGE_USERS", "MANAGE_SYSTEM_DATA", "ACCESS_GLOBAL_CHAT");
    assertThat(session.get("token").asText()).isNotBlank();
  }

  @Test
  void forestPaginationUsesPagedRelationalResponse() throws Exception {
    String token =
        login("authority@forestapp.ro", "Password123!", "oversight-fir-signal")
            .get("token")
            .asText();

    mockMvc
        .perform(
            get("/api/forests")
                .param("page", "1")
                .param("size", "1")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(1))
        .andExpect(jsonPath("$.size").value(1))
        .andExpect(jsonPath("$.totalItems").value(Matchers.greaterThanOrEqualTo(2)))
        .andExpect(jsonPath("$.items[0].name").isNotEmpty());
  }

  @Test
  void requestPaginationAndStatusFilterUsePersistedData() throws Exception {
    String token =
        login("contractor@forestapp.ro", "Password123!", "pine-ridge-echo")
            .get("token")
            .asText();

    mockMvc
        .perform(
            get("/api/requests")
                .param("page", "1")
                .param("size", "5")
                .param("status", "SUBMITTED")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(1))
        .andExpect(jsonPath("$.items.length()").value(Matchers.greaterThanOrEqualTo(1)))
        .andExpect(jsonPath("$.items[0].status").value("SUBMITTED"));
  }

  @Test
  void adminCanCreateUpdateAndDeleteUser() throws Exception {
    String token =
        login("authority@forestapp.ro", "Password123!", "oversight-fir-signal")
            .get("token")
            .asText();

    Map<String, Object> payload = new LinkedHashMap<String, Object>();
    payload.put("name", "Demo User");
    payload.put("email", "demo.user@forestapp.ro");
    payload.put("password", "Password123!");
    payload.put("securityPhrase", "demo-user-secure");
    payload.put("role", "CONTRACTOR");
    payload.put("accessRoles", Arrays.asList("USER"));

    String response =
        mockMvc
            .perform(
                post("/api/admin/users")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(payload)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("demo.user@forestapp.ro"))
            .andExpect(jsonPath("$.accessRoles", Matchers.hasItem("USER")))
            .andReturn()
            .getResponse()
            .getContentAsString();

    JsonNode createdUser = objectMapper.readTree(response);
    Long userId = createdUser.get("id").asLong();

    payload.put("name", "Updated Demo User");

    mockMvc
        .perform(
            put("/api/admin/users/{id}", userId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Demo User"));

    mockMvc
        .perform(delete("/api/admin/users/{id}", userId).header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());
  }

  @Test
  void chatRoundTripAndPresenceRespondForAuthenticatedUsers() throws Exception {
    String token =
        login("contractor@forestapp.ro", "Password123!", "pine-ridge-echo")
            .get("token")
            .asText();

    mockMvc
        .perform(
            post("/api/chat/messages")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"Final platform chat integration test\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").value("Final platform chat integration test"))
        .andExpect(
            jsonPath(
                "$.storageMode",
                Matchers.anyOf(Matchers.is("REDIS"), Matchers.is("IN_MEMORY_FALLBACK"))));

    mockMvc
        .perform(get("/api/chat/messages").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].content").isNotEmpty());

    mockMvc
        .perform(get("/api/chat/presence").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.activeCount", Matchers.greaterThanOrEqualTo(1)))
        .andExpect(
            jsonPath(
                "$.storageMode",
                Matchers.anyOf(Matchers.is("REDIS"), Matchers.is("IN_MEMORY_FALLBACK"))));
  }

  private JsonNode login(String email, String password, String securityPhrase) throws Exception {
    MvcResult startResult =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        objectMapper.writeValueAsString(credentials(email, password))))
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

  private Map<String, String> credentials(String email, String password) {
    Map<String, String> credentials = new LinkedHashMap<String, String>();
    credentials.put("email", email);
    credentials.put("password", password);
    return credentials;
  }

  private List<String> textValues(JsonNode arrayNode) {
    return StreamSupport.stream(arrayNode.spliterator(), false)
        .map(JsonNode::asText)
        .collect(java.util.stream.Collectors.toList());
  }
}

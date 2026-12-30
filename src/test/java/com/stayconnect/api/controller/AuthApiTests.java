package com.stayconnect.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Exercises login with real tokens. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthApiTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void rejectsMissingTokenAndBadCredentials() throws Exception {
        expectError(mvc.perform(get("/api/v1/anything")), 401, "A valid access token is required")
                .andExpect(header().exists("WWW-Authenticate"));
        expectError(mvc.perform(get("/api/v1/anything").header("Authorization", "Bearer bad")),
                401, "A valid access token is required");
        expectError(login("admin", "wrong-password"), 401, "Invalid username or password");
        login("nobody", "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    void servesDashboardPageWithoutLogin() throws Exception {
        mvc.perform(get("/dashboard.html")).andExpect(status().isOk());
    }

    @Test
    void loginIssuesAnAcceptedToken() throws Exception {
        String body = login("admin", "Admin@12345").andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.data.accessToken");

        // 403 rather than 401: the token is valid, but no rule opens this path.
        expectError(mvc.perform(get("/api/v1/anything").header("Authorization", "Bearer " + token)),
                403, "You do not have permission to access this resource");
    }

    private static ResultActions expectError(ResultActions result, int status, String message) throws Exception {
        return result.andExpect(status().is(status))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.message").value(message));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "%s"}""".formatted(username, password)));
    }
}

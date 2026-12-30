package com.stayconnect.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CustomerApiTests {

    private static final String CUSTOMERS = "/api/v1/customers";

    @Autowired
    private MockMvc mvc;

    private String token;

    @BeforeEach
    void logIn() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "superadmin", "password": "SuperAdmin@12345"}"""))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = JsonPath.read(body, "$.data.accessToken");
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get(CUSTOMERS)).andExpect(status().isUnauthorized());
    }

    @Test
    void managesCustomers() throws Exception {
        String url = CUSTOMERS + "/" + create("Asha@Example.com");

        send(get(url), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("asha@example.com"))
                .andExpect(jsonPath("$.data.hotelId").value(5))
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());
        send(get(CUSTOMERS), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].email").value("asha@example.com"))
                .andExpect(jsonPath("$.data.page.totalElements").value(1));
        send(put(url), customer("asha@example.com").replace("Pune", "Mumbai").replace("5}", "7}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.address").value("Mumbai"))
                .andExpect(jsonPath("$.data.hotelId").value(7));
        send(delete(url), null).andExpect(status().isOk());
        send(get(url), null).andExpect(status().isOk()).andExpect(jsonPath("$.data.activeInd").value(0));
        send(get(CUSTOMERS), null).andExpect(jsonPath("$.data.page.totalElements").value(0));
        send(get(CUSTOMERS + "/999999"), null).andExpect(status().isNotFound());
        // A deleted customer's email can be used again.
        create("asha@example.com");
        send(put(url), customer("asha@example.com")).andExpect(status().isConflict());
    }

    @Test
    void reportsClientErrors() throws Exception {
        create("first@example.com");
        int second = create("second@example.com");

        send(post(CUSTOMERS), customer("FIRST@example.com")).andExpect(status().isConflict());
        send(put(CUSTOMERS + "/" + second), customer("first@example.com")).andExpect(status().isConflict());
        send(post(CUSTOMERS), customer("not-an-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
        send(get(CUSTOMERS + "?sort=unknown"), null).andExpect(status().isBadRequest());
    }

    private int create(String email) throws Exception {
        String body = send(post(CUSTOMERS), customer(email))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data.id");
    }

    @Test
    void storesDateOfBirth() throws Exception {
        String withoutDob = customer("asha@example.com");
        String withDob = withoutDob.replace("}", ", \"dateOfBirth\": \"1995-04-20\"}");
        String body = send(post(CUSTOMERS), withDob)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = CUSTOMERS + "/" + JsonPath.read(body, "$.data.id");

        send(get(url), null).andExpect(jsonPath("$.data.dateOfBirth").value("1995-04-20"));
        send(put(url), withDob.replace("1995", "2999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dateOfBirth").exists());
        send(put(url), withDob.replace("1995-04-20", "20-04-1995")).andExpect(status().isBadRequest());
        // Optional, like phone and address: leaving it out clears it.
        send(put(url), withoutDob).andExpect(status().isOk()).andExpect(jsonPath("$.data.dateOfBirth").isEmpty());
    }

    @Test
    void storesActiveInd() throws Exception {
        String active = customer("asha@example.com");
        String inactive = active.replace("}", ", \"activeInd\": 0}");
        String body = send(post(CUSTOMERS), active)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.activeInd").value(1))
                .andReturn().getResponse().getContentAsString();
        String url = CUSTOMERS + "/" + JsonPath.read(body, "$.data.id");

        send(put(url), inactive).andExpect(status().isOk()).andExpect(jsonPath("$.data.activeInd").value(0));
        // Leaving the field out keeps the stored value.
        send(put(url), active).andExpect(status().isOk()).andExpect(jsonPath("$.data.activeInd").value(0));
        send(put(url), active.replace("}", ", \"activeInd\": 2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.activeInd").exists());
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        request.header("Authorization", "Bearer " + token);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mvc.perform(request);
    }

    private static String customer(String email) {
        return """
                {"firstName": "Asha", "lastName": "Rao", "email": "%s",
                 "phone": "+91 9876543210", "address": "Pune", "hotelId": 5}""".formatted(email);
    }
}

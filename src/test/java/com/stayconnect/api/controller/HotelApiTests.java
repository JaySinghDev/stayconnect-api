package com.stayconnect.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.stayconnect.api.entity.HotelType;
import com.stayconnect.api.repository.HotelTypeRepository;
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
class HotelApiTests {

    private static final String HOTELS = "/api/v1/hotels";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private HotelTypeRepository hotelTypes;

    private String token;

    private Long resortId;

    @BeforeEach
    void addHotelType() {
        resortId = hotelTypes.save(new HotelType("Resort")).getId();
    }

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
        mvc.perform(get(HOTELS)).andExpect(status().isUnauthorized());
    }

    @Test
    void managesHotels() throws Exception {
        String body = send(post(HOTELS), hotel("Sea View"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String url = HOTELS + "/" + JsonPath.read(body, "$.data.id");

        send(get(url), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hotelName").value("Sea View"))
                .andExpect(jsonPath("$.data.hotelType").value("Resort"))
                .andExpect(jsonPath("$.data.hotelTypeId").value(resortId))
                .andExpect(jsonPath("$.data.createdAt").exists());
        send(get(HOTELS), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page.totalElements").value(1));
        send(put(url), hotel("Hill View"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hotelName").value("Hill View"));
        send(delete(url), null).andExpect(status().isOk());
        send(get(url), null).andExpect(status().isOk()).andExpect(jsonPath("$.data.activeInd").value(0));
        send(get(HOTELS), null).andExpect(jsonPath("$.data.page.totalElements").value(0));
        send(get(HOTELS + "/999999"), null).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankName() throws Exception {
        send(post(HOTELS), hotel(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.hotelName").exists());
    }

    @Test
    void rejectsMissingOrUnknownType() throws Exception {
        send(post(HOTELS), """
                {"hotelName": "Sea View"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.hotelTypeId").exists());
        send(post(HOTELS), """
                {"hotelName": "Sea View", "hotelTypeId": 999999}""")
                .andExpect(status().isNotFound());
    }

    @Test
    void listsHotelTypes() throws Exception {
        HotelType closed = new HotelType("Closed");
        closed.setActiveInd(HotelType.INACTIVE);
        hotelTypes.save(closed);

        mvc.perform(get("/api/v1/hotel-types")).andExpect(status().isUnauthorized());
        send(get("/api/v1/hotel-types"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(resortId))
                .andExpect(jsonPath("$.data[0].typeName").value("Resort"))
                .andExpect(jsonPath("$.data[0].activeInd").value(1));
    }

    @Test
    void storesActiveInd() throws Exception {
        String active = hotel("Sea View");
        String inactive = active.replace("}", ", \"activeInd\": 0}");
        String body = send(post(HOTELS), active)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.activeInd").value(1))
                .andReturn().getResponse().getContentAsString();
        String url = HOTELS + "/" + JsonPath.read(body, "$.data.id");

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

    private String hotel(String name) {
        return """
                {"hotelName": "%s", "hotelTypeId": %d}""".formatted(name, resortId);
    }
}

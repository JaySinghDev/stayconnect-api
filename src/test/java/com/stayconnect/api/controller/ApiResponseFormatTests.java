package com.stayconnect.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.stayconnect.api.dto.response.HotelResponse;
import com.stayconnect.api.exception.ResourceNotFoundException;
import com.stayconnect.api.service.HotelService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Checks that successes and errors share one body format. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiResponseFormatTests {

    private static final String HOTELS = "/api/v1/hotels";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private HotelService hotelService;

    @Test
    void wrapsSuccesses() throws Exception {
        when(hotelService.create(any())).thenReturn(
                new HotelResponse(1L, "Sea View", 2L, "Resort", 1, Instant.now(), Instant.now()));

        expect(post("/stayconnect" + HOTELS).contextPath("/stayconnect")
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"hotelName": "Sea View", "hotelTypeId": 2}"""), 201, "Hotel created successfully")
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(header().string("Location", "http://localhost/stayconnect/api/v1/hotels/1"));
        expect(delete(HOTELS + "/1"), 200, "Hotel deleted successfully");
    }

    @Test
    void wrapsErrors() throws Exception {
        when(hotelService.getById(9L)).thenThrow(new ResourceNotFoundException("Hotel", 9L));
        when(hotelService.getById(10L)).thenThrow(new IllegalStateException("secret detail"));

        expect(get(HOTELS + "/9"), 404, "Hotel not found with id 9");
        expect(get(HOTELS + "/10"), 500, "Something went wrong. Please try again later");
        expect(get(HOTELS + "/abc"), 400, null);
        expect(patch(HOTELS + "/1"), 405, null);
        expect(post(HOTELS).contentType(MediaType.TEXT_PLAIN).content("x"), 415, null);
        expect(post(HOTELS).contentType(MediaType.APPLICATION_JSON).content("{bad"), 400, "Failed to read request");
        expect(post(HOTELS).contentType(MediaType.APPLICATION_JSON).content("{}"), 400, "Validation failed")
                .andExpect(jsonPath("$.errors.hotelName").exists())
                .andExpect(jsonPath("$.errors.hotelTypeId").exists());
    }

    private ResultActions expect(MockHttpServletRequestBuilder request, int status, String message)
            throws Exception {
        ResultActions result = mvc.perform(request.with(user("admin").roles("SUPERADMIN")))
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.success").value(status < 400))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.message").isNotEmpty());
        if (message != null) {
            result.andExpect(jsonPath("$.message").value(message));
        }
        return result;
    }
}

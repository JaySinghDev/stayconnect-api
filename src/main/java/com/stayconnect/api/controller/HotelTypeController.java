package com.stayconnect.api.controller;

import com.stayconnect.api.dto.response.ApiResponse;
import com.stayconnect.api.dto.response.HotelTypeResponse;
import com.stayconnect.api.service.HotelTypeService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hotel-types")
public class HotelTypeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(HotelTypeController.class);

    private final HotelTypeService hotelTypeService;

    public HotelTypeController(HotelTypeService hotelTypeService) {
        this.hotelTypeService = hotelTypeService;
    }

    @GetMapping
    public ApiResponse<List<HotelTypeResponse>> getAll() {
        LOGGER.info("Request to list hotel types");
        return ApiResponse.ok("Hotel types fetched successfully", hotelTypeService.getAll());
    }
}

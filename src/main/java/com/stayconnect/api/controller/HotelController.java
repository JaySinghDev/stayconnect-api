package com.stayconnect.api.controller;

import com.stayconnect.api.dto.request.HotelRequest;
import com.stayconnect.api.dto.response.ApiResponse;
import com.stayconnect.api.dto.response.HotelOptionResponse;
import com.stayconnect.api.dto.response.HotelResponse;
import com.stayconnect.api.service.HotelService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/hotels")
public class HotelController {

    private static final Logger LOGGER = LoggerFactory.getLogger(HotelController.class);

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public ApiResponse<PagedModel<HotelResponse>> getAll(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        LOGGER.info("Request to list hotels: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return ApiResponse.ok("Hotels fetched successfully", new PagedModel<>(hotelService.getAll(pageable)));
    }

    @GetMapping("/options")
    public ApiResponse<List<HotelOptionResponse>> getOptions() {
        LOGGER.info("Request to list hotel options");
        return ApiResponse.ok("Hotels fetched successfully", hotelService.getOptions());
    }

    @GetMapping("/{id}")
    public ApiResponse<HotelResponse> getById(@PathVariable Long id) {
        LOGGER.info("Request to get hotel: id={}", id);
        return ApiResponse.ok("Hotel fetched successfully", hotelService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HotelResponse>> create(@Valid @RequestBody HotelRequest request) {
        LOGGER.info("Request to create hotel");
        HotelResponse created = hotelService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").build(created.id());
        return ResponseEntity.created(location)
                .body(ApiResponse.created("Hotel created successfully", created));
    }

    @PutMapping("/{id}")
    public ApiResponse<HotelResponse> update(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        LOGGER.info("Request to update hotel: id={}", id);
        return ApiResponse.ok("Hotel updated successfully", hotelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        LOGGER.info("Request to delete hotel: id={}", id);
        hotelService.delete(id);
        return ApiResponse.ok("Hotel deleted successfully", null);
    }
}

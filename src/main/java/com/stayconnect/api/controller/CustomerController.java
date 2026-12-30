package com.stayconnect.api.controller;

import com.stayconnect.api.dto.request.CustomerRequest;
import com.stayconnect.api.dto.request.MyDetailsRequest;
import com.stayconnect.api.dto.response.ApiResponse;
import com.stayconnect.api.dto.response.CustomerResponse;
import com.stayconnect.api.service.CustomerService;
import jakarta.validation.Valid;
import java.net.URI;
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
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ApiResponse<PagedModel<CustomerResponse>> getAll(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        LOGGER.info("Request to list customers: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return ApiResponse.ok("Customers fetched successfully", new PagedModel<>(customerService.getAll(pageable)));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> getById(@PathVariable Long id) {
        LOGGER.info("Request to get customer: id={}", id);
        return ApiResponse.ok("Customer fetched successfully", customerService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest request) {
        LOGGER.info("Request to create customer");
        CustomerResponse created = customerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").build(created.id());
        return ResponseEntity.created(location)
                .body(ApiResponse.created("Customer created successfully", created));
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        LOGGER.info("Request to update customer: id={}", id);
        return ApiResponse.ok("Customer updated successfully", customerService.update(id, request));
    }

    @PutMapping("/me")
    public ApiResponse<CustomerResponse> saveMyDetails(@Valid @RequestBody MyDetailsRequest request) {
        LOGGER.info("Request to save own customer details");
        return ApiResponse.ok("Your details are saved", customerService.saveMyDetails(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        LOGGER.info("Request to delete customer: id={}", id);
        customerService.delete(id);
        return ApiResponse.ok("Customer deleted successfully", null);
    }
}

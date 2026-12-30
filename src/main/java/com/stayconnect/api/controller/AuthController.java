package com.stayconnect.api.controller;

import com.stayconnect.api.dto.request.LoginRequest;
import com.stayconnect.api.dto.response.ApiResponse;
import com.stayconnect.api.dto.response.TokenResponse;
import com.stayconnect.api.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        LOGGER.info("Login request received");
        return ApiResponse.ok("Login successful", authService.login(request));
    }
}

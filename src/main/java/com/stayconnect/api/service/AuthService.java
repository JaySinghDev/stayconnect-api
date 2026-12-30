package com.stayconnect.api.service;

import com.stayconnect.api.dto.request.LoginRequest;
import com.stayconnect.api.dto.response.TokenResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);
}

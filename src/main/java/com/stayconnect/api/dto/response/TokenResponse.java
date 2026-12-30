package com.stayconnect.api.dto.response;

import java.time.Instant;

public record TokenResponse(String accessToken, String tokenType, Instant expiresAt, String role) {
}

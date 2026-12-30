package com.stayconnect.api.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate dateOfBirth,
        String phone,
        String address,
        Long hotelId,
        Integer activeInd,
        Instant createdAt,
        Instant updatedAt) {
}

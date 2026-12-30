package com.stayconnect.api.dto.response;

import java.time.Instant;

public record HotelResponse(
        Long id,
        String hotelName,
        Long hotelTypeId,
        String hotelType,
        Integer activeInd,
        Instant createdAt,
        Instant updatedAt) {
}

package com.stayconnect.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** @param activeInd 1 = active, 0 = inactive; when omitted, new records are active and updates keep the value */
public record HotelRequest(
        @NotBlank @Size(max = 255) String hotelName,
        @NotNull @Positive Long hotelTypeId,
        @Min(0) @Max(1) Integer activeInd) {
}

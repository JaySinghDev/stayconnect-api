package com.stayconnect.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** @param activeInd 1 = active, 0 = inactive; when omitted, new records are active and updates keep the value */
public record CustomerRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 254) String email,
        @Past LocalDate dateOfBirth,
        @Pattern(regexp = "^\\+?[0-9 -]{7,19}$", message = "must be a valid phone number") String phone,
        @Size(max = 255) String address,
        @Positive Long hotelId,
        @Min(0) @Max(1) Integer activeInd) {
}

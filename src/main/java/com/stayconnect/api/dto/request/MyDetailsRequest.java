package com.stayconnect.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** The details that customers fill in about themselves. */
public record MyDetailsRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 254) String email,
        @Past LocalDate dateOfBirth,
        @Pattern(regexp = "^\\+?[0-9 -]{7,19}$", message = "must be a valid phone number") String phone,
        @Size(max = 255) String address,
        @NotNull @Positive Long hotelId) {

    public CustomerRequest toCustomerRequest() {
        return new CustomerRequest(firstName, lastName, email, dateOfBirth, phone, address, hotelId, null);
    }
}

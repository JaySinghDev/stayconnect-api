package com.stayconnect.api.mapper;

import com.stayconnect.api.dto.request.CustomerRequest;
import com.stayconnect.api.dto.response.CustomerResponse;
import com.stayconnect.api.entity.Customer;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public void updateEntity(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(normalizeEmail(request.email()));
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        customer.setHotelId(request.hotelId());
        if (request.activeInd() != null) {
            customer.setActiveInd(request.activeInd());
        }
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getDateOfBirth(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getHotelId(),
                customer.getActiveInd(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }

    /** Emails are stored in lower case so uniqueness ignores case. */
    public String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}

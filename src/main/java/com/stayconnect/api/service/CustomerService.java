package com.stayconnect.api.service;

import com.stayconnect.api.dto.request.CustomerRequest;
import com.stayconnect.api.dto.request.MyDetailsRequest;
import com.stayconnect.api.dto.response.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    Page<CustomerResponse> getAll(Pageable pageable);

    CustomerResponse getById(Long id);

    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);

    /** Creates or updates the logged-in customer's own record. */
    CustomerResponse saveMyDetails(MyDetailsRequest request);

    void delete(Long id);
}

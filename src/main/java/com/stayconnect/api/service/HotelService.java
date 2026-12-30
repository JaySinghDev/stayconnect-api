package com.stayconnect.api.service;

import com.stayconnect.api.dto.request.HotelRequest;
import com.stayconnect.api.dto.response.HotelOptionResponse;
import com.stayconnect.api.dto.response.HotelResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface HotelService {

    Page<HotelResponse> getAll(Pageable pageable);

    /** Every active hotel, for any logged-in user to choose from. */
    List<HotelOptionResponse> getOptions();

    HotelResponse getById(Long id);

    HotelResponse create(HotelRequest request);

    HotelResponse update(Long id, HotelRequest request);

    void delete(Long id);
}

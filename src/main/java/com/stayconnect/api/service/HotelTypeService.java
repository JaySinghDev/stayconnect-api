package com.stayconnect.api.service;

import com.stayconnect.api.dto.response.HotelTypeResponse;
import java.util.List;

public interface HotelTypeService {

    List<HotelTypeResponse> getAll();
}

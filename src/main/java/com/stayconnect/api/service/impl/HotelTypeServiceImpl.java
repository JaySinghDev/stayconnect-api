package com.stayconnect.api.service.impl;

import com.stayconnect.api.dto.response.HotelTypeResponse;
import com.stayconnect.api.entity.HotelType;
import com.stayconnect.api.repository.HotelTypeRepository;
import com.stayconnect.api.service.HotelTypeService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HotelTypeServiceImpl implements HotelTypeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HotelTypeServiceImpl.class);

    private final HotelTypeRepository hotelTypeRepository;

    public HotelTypeServiceImpl(HotelTypeRepository hotelTypeRepository) {
        this.hotelTypeRepository = hotelTypeRepository;
    }

    @Override
    public List<HotelTypeResponse> getAll() {
        List<HotelTypeResponse> types = hotelTypeRepository.findByActiveIndOrderById(HotelType.ACTIVE).stream()
                .map(type -> new HotelTypeResponse(type.getId(), type.getTypeName(), type.getActiveInd()))
                .toList();
        LOGGER.info("Fetched {} active hotel types", types.size());
        return types;
    }
}

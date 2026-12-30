package com.stayconnect.api.mapper;

import com.stayconnect.api.dto.request.HotelRequest;
import com.stayconnect.api.dto.response.HotelResponse;
import com.stayconnect.api.entity.Hotel;
import com.stayconnect.api.entity.HotelType;
import org.springframework.stereotype.Component;

@Component
public class HotelMapper {

    public void updateEntity(Hotel hotel, HotelRequest request, HotelType hotelType) {
        hotel.setHotelName(request.hotelName());
        hotel.setHotelType(hotelType);
        if (request.activeInd() != null) {
            hotel.setActiveInd(request.activeInd());
        }
    }

    public HotelResponse toResponse(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getHotelName(),
                hotel.getHotelType().getId(),
                hotel.getHotelType().getTypeName(),
                hotel.getActiveInd(),
                hotel.getCreatedAt(),
                hotel.getUpdatedAt());
    }
}

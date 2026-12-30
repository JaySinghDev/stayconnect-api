package com.stayconnect.api.service.impl;

import com.stayconnect.api.dto.request.HotelRequest;
import com.stayconnect.api.dto.response.HotelOptionResponse;
import com.stayconnect.api.dto.response.HotelResponse;
import com.stayconnect.api.entity.Customer;
import com.stayconnect.api.entity.Hotel;
import com.stayconnect.api.entity.HotelType;
import com.stayconnect.api.exception.ResourceNotFoundException;
import com.stayconnect.api.mapper.HotelMapper;
import com.stayconnect.api.repository.CustomerRepository;
import com.stayconnect.api.repository.HotelRepository;
import com.stayconnect.api.repository.HotelTypeRepository;
import com.stayconnect.api.security.CurrentUser;
import com.stayconnect.api.security.Role;
import com.stayconnect.api.service.HotelService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HotelServiceImpl implements HotelService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HotelServiceImpl.class);

    private final HotelRepository hotelRepository;
    private final HotelTypeRepository hotelTypeRepository;
    private final CustomerRepository customerRepository;
    private final HotelMapper hotelMapper;
    private final CurrentUser currentUser;

    public HotelServiceImpl(HotelRepository hotelRepository, HotelTypeRepository hotelTypeRepository,
            CustomerRepository customerRepository, HotelMapper hotelMapper, CurrentUser currentUser) {
        this.hotelRepository = hotelRepository;
        this.hotelTypeRepository = hotelTypeRepository;
        this.customerRepository = customerRepository;
        this.hotelMapper = hotelMapper;
        this.currentUser = currentUser;
    }

    @Override
    public Page<HotelResponse> getAll(Pageable pageable) {
        Page<HotelResponse> hotels = findVisible(pageable).map(hotelMapper::toResponse);
        LOGGER.info("Fetched {} of {} active hotels", hotels.getNumberOfElements(), hotels.getTotalElements());
        return hotels;
    }

    @Override
    public List<HotelOptionResponse> getOptions() {
        List<HotelOptionResponse> options = hotelRepository.findByActiveIndOrderByHotelName(Hotel.ACTIVE).stream()
                .map(hotel -> new HotelOptionResponse(
                        hotel.getId(), hotel.getHotelName(), hotel.getHotelType().getTypeName()))
                .toList();
        LOGGER.info("Fetched {} hotel options", options.size());
        return options;
    }

    @Override
    public HotelResponse getById(Long id) {
        Hotel hotel = findHotel(id);
        if (currentUser.role() != Role.SUPERADMIN && !(hotel.isActive() && id.equals(ownHotelId()))) {
            // The same answer as for an unknown id, so other hotels' ids are not revealed.
            throw new ResourceNotFoundException("Hotel", id);
        }
        return hotelMapper.toResponse(hotel);
    }

    @Override
    @Transactional
    public HotelResponse create(HotelRequest request) {
        Hotel hotel = new Hotel();
        hotelMapper.updateEntity(hotel, request, findHotelType(request.hotelTypeId()));
        HotelResponse created = hotelMapper.toResponse(hotelRepository.save(hotel));
        LOGGER.info("Hotel created: id={}", created.id());
        return created;
    }

    @Override
    @Transactional
    public HotelResponse update(Long id, HotelRequest request) {
        Hotel hotel = findHotel(id);
        hotelMapper.updateEntity(hotel, request, findHotelType(request.hotelTypeId()));
        // Flush so the response carries the new updatedAt value.
        HotelResponse updated = hotelMapper.toResponse(hotelRepository.saveAndFlush(hotel));
        LOGGER.info("Hotel updated: id={}", id);
        return updated;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // Soft delete: the row stays and can be made active again with an update.
        findHotel(id).setActiveInd(Hotel.INACTIVE);
        LOGGER.info("Hotel deactivated: id={}", id);
    }

    private Page<Hotel> findVisible(Pageable pageable) {
        if (currentUser.role() == Role.SUPERADMIN) {
            return hotelRepository.findByActiveInd(Hotel.ACTIVE, pageable);
        }
        Long hotelId = ownHotelId();
        return hotelId == null ? Page.empty(pageable)
                : hotelRepository.findByActiveIndAndId(Hotel.ACTIVE, hotelId, pageable);
    }

    /** The manager's hotel, or the customer's; null when the customer has none. */
    private Long ownHotelId() {
        if (currentUser.role() == Role.ADMIN) {
            return currentUser.hotelId();
        }
        return customerRepository.findByUsername(currentUser.username())
                .filter(Customer::isActive)
                .map(Customer::getHotelId)
                .orElse(null);
    }

    private Hotel findHotel(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", id));
    }

    private HotelType findHotelType(Long id) {
        return hotelTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel type", id));
    }
}

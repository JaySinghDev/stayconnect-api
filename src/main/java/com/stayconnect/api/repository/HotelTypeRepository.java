package com.stayconnect.api.repository;

import com.stayconnect.api.entity.HotelType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelTypeRepository extends JpaRepository<HotelType, Long> {

    List<HotelType> findByActiveIndOrderById(Integer activeInd);
}

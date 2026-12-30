package com.stayconnect.api.repository;

import com.stayconnect.api.entity.Hotel;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    /** Loads each hotel's type in the same query. */
    @EntityGraph(attributePaths = "hotelType")
    Page<Hotel> findByActiveInd(Integer activeInd, Pageable pageable);

    @EntityGraph(attributePaths = "hotelType")
    Page<Hotel> findByActiveIndAndId(Integer activeInd, Long id, Pageable pageable);

    @EntityGraph(attributePaths = "hotelType")
    List<Hotel> findByActiveIndOrderByHotelName(Integer activeInd);
}

package com.stayconnect.api.repository;

import com.stayconnect.api.entity.Customer;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Page<Customer> findByActiveInd(Integer activeInd, Pageable pageable);

    Page<Customer> findByActiveIndAndHotelId(Integer activeInd, Long hotelId, Pageable pageable);

    Page<Customer> findByActiveIndAndUsername(Integer activeInd, String username, Pageable pageable);

    Optional<Customer> findByUsername(String username);

    boolean existsByEmailAndActiveInd(String email, Integer activeInd);

    boolean existsByEmailAndActiveIndAndIdNot(String email, Integer activeInd, Long id);
}

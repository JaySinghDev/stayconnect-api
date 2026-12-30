package com.stayconnect.api.service.impl;

import com.stayconnect.api.dto.request.CustomerRequest;
import com.stayconnect.api.dto.request.MyDetailsRequest;
import com.stayconnect.api.dto.response.CustomerResponse;
import com.stayconnect.api.entity.Customer;
import com.stayconnect.api.entity.Hotel;
import com.stayconnect.api.exception.DuplicateResourceException;
import com.stayconnect.api.exception.ResourceNotFoundException;
import com.stayconnect.api.mapper.CustomerMapper;
import com.stayconnect.api.repository.CustomerRepository;
import com.stayconnect.api.repository.HotelRepository;
import com.stayconnect.api.security.CurrentUser;
import com.stayconnect.api.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final HotelRepository hotelRepository;
    private final CustomerMapper customerMapper;
    private final CurrentUser currentUser;

    public CustomerServiceImpl(CustomerRepository customerRepository, HotelRepository hotelRepository,
            CustomerMapper customerMapper, CurrentUser currentUser) {
        this.customerRepository = customerRepository;
        this.hotelRepository = hotelRepository;
        this.customerMapper = customerMapper;
        this.currentUser = currentUser;
    }

    @Override
    public Page<CustomerResponse> getAll(Pageable pageable) {
        Page<CustomerResponse> customers = findVisible(pageable).map(customerMapper::toResponse);
        LOGGER.info("Fetched {} of {} active customers", customers.getNumberOfElements(), customers.getTotalElements());
        return customers;
    }

    @Override
    public CustomerResponse getById(Long id) {
        Customer customer = findCustomer(id);
        if (!canSee(customer)) {
            // The same answer as for an unknown id, so other customers' ids are not revealed.
            throw new ResourceNotFoundException("Customer", id);
        }
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.existsByEmailAndActiveInd(
                customerMapper.normalizeEmail(request.email()), Customer.ACTIVE)) {
            throw duplicateEmail();
        }
        Customer customer = new Customer();
        customerMapper.updateEntity(customer, request);
        CustomerResponse created = customerMapper.toResponse(customerRepository.save(customer));
        LOGGER.info("Customer created: id={}", created.id());
        return created;
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = findCustomer(id);
        if (customerRepository.existsByEmailAndActiveIndAndIdNot(
                customerMapper.normalizeEmail(request.email()), Customer.ACTIVE, id)) {
            throw duplicateEmail();
        }
        customerMapper.updateEntity(customer, request);
        // Flush so the response carries the new updatedAt value.
        CustomerResponse updated = customerMapper.toResponse(customerRepository.saveAndFlush(customer));
        LOGGER.info("Customer updated: id={}", id);
        return updated;
    }

    @Override
    @Transactional
    public CustomerResponse saveMyDetails(MyDetailsRequest request) {
        String username = currentUser.username();
        Customer customer = customerRepository.findByUsername(username).orElseGet(() -> {
            Customer created = new Customer();
            created.setUsername(username);
            return created;
        });
        if (!customer.isActive()) {
            // Customers must not be able to undo their own removal.
            throw new AccessDeniedException("The customer record is inactive");
        }
        String email = customerMapper.normalizeEmail(request.email());
        boolean emailTaken = customer.getId() == null
                ? customerRepository.existsByEmailAndActiveInd(email, Customer.ACTIVE)
                : customerRepository.existsByEmailAndActiveIndAndIdNot(email, Customer.ACTIVE, customer.getId());
        if (emailTaken) {
            throw duplicateEmail();
        }
        hotelRepository.findById(request.hotelId())
                .filter(Hotel::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", request.hotelId()));
        customerMapper.updateEntity(customer, request.toCustomerRequest());
        CustomerResponse saved = customerMapper.toResponse(customerRepository.saveAndFlush(customer));
        LOGGER.info("Customer saved their own details: id={}", saved.id());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // Soft delete: the row stays and can be made active again with an update.
        findCustomer(id).setActiveInd(Customer.INACTIVE);
        LOGGER.info("Customer deactivated: id={}", id);
    }

    private Page<Customer> findVisible(Pageable pageable) {
        return switch (currentUser.role()) {
            case SUPERADMIN -> customerRepository.findByActiveInd(Customer.ACTIVE, pageable);
            case ADMIN -> customerRepository.findByActiveIndAndHotelId(
                    Customer.ACTIVE, currentUser.hotelId(), pageable);
            case USER -> customerRepository.findByActiveIndAndUsername(
                    Customer.ACTIVE, currentUser.username(), pageable);
        };
    }

    private boolean canSee(Customer customer) {
        return switch (currentUser.role()) {
            case SUPERADMIN -> true;
            case ADMIN -> customer.isActive() && currentUser.hotelId().equals(customer.getHotelId());
            case USER -> customer.isActive() && currentUser.username().equals(customer.getUsername());
        };
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private static DuplicateResourceException duplicateEmail() {
        return new DuplicateResourceException("A customer with this email already exists");
    }
}

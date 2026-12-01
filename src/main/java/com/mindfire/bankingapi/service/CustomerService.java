package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.dto.CreateCustomerRequest;
import com.mindfire.bankingapi.exception.CustomerNotFoundException;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Customer;
import com.mindfire.bankingapi.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(CreateCustomerRequest request) {
        validate(request);

        String email = request.email().toLowerCase();
        if (customerRepository.existsByEmail(email)) {
            log.warn("Duplicate email attempted: {}", email);
            throw new InvalidRequestException("Email already registered");
        }

        String customerId = customerRepository.nextCustomerId();
        Customer customer = new Customer(customerId, request.name().trim(), email, request.phone());

        try {
            customerRepository.save(customer);
        } catch (DuplicateKeyException e) {
            log.warn("Duplicate email blocked by database: {}", email);
            throw new InvalidRequestException("Email already registered");
        }

        log.info("Customer created: {}", customerId);
        return customer;
    }

    public Customer getCustomer(String customerId) {
        log.debug("Fetching customer: {}", customerId);
        return customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.warn("Customer not found: {}", customerId);
                    return new CustomerNotFoundException(customerId);
                });
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    private void validate(CreateCustomerRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidRequestException("Name cannot be empty");
        }
        if (request.email() == null || !request.email().matches("^[\\w.]+@[\\w]+\\.[a-zA-Z]{2,}$")) {
            throw new InvalidRequestException("Invalid email");
        }
        if (request.phone() == null || !request.phone().matches("^[6-9]\\d{9}$")) {
            throw new InvalidRequestException("Phone number must be 10 digits");
        }
    }
}

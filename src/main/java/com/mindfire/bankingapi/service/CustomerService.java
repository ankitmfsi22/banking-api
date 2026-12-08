package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.dto.CreateCustomerRequest;
import com.mindfire.bankingapi.dto.UpdateCustomerRequest;
import com.mindfire.bankingapi.exception.CustomerNotFoundException;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Customer;
import com.mindfire.bankingapi.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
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
        validateName(request.name());
        if (request.email() == null || !request.email().matches("^[\\w.]+@[\\w]+\\.[a-zA-Z]{2,}$")) {
            throw new InvalidRequestException("Invalid email");
        }
        validatePhone(request.phone());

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

    public Customer updateCustomer(String customerId, UpdateCustomerRequest request) {
        validateName(request.name());
        validatePhone(request.phone());

        int updatedRows = customerRepository.update(customerId, request.name().trim(), request.phone());
        if (updatedRows == 0) {
            throw new CustomerNotFoundException(customerId);
        }

        log.info("Customer updated: {}", customerId);
        return getCustomer(customerId);
    }

    public void deleteCustomer(String customerId) {
        int deletedRows;
        try {
            deletedRows = customerRepository.deleteById(customerId);
        } catch (DataIntegrityViolationException e) {
            log.warn("Delete blocked, customer has accounts: {}", customerId);
            throw new InvalidRequestException("Customer has accounts and cannot be deleted");
        }

        if (deletedRows == 0) {
            throw new CustomerNotFoundException(customerId);
        }
        log.info("Customer deleted: {}", customerId);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidRequestException("Name cannot be empty");
        }
    }

    private void validatePhone(String phone) {
        if (phone == null || !phone.matches("^[6-9]\\d{9}$")) {
            throw new InvalidRequestException("Phone number must be 10 digits");
        }
    }
}

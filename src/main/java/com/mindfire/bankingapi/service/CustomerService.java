package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.dto.CreateCustomerRequest;
import com.mindfire.bankingapi.exception.CustomerNotFoundException;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CustomerService {
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final Map<String, Customer> customersById = new ConcurrentHashMap<>();
    private final Map<String, Customer> customersByEmail = new ConcurrentHashMap<>();
    private final AtomicInteger customerCounter = new AtomicInteger(1001);

    public Customer createCustomer(CreateCustomerRequest request) {
        validate(request);

        String email = request.email().toLowerCase();
        if (customersByEmail.containsKey(email)) {
            log.warn("Duplicate email attempted: {}", email);
            throw new InvalidRequestException("Email already registered");
        }

        String customerId = "CUST" + customerCounter.getAndIncrement();
        Customer customer = new Customer(customerId, request.name().trim(), email, request.phone());

        customersById.put(customerId, customer);
        customersByEmail.put(email, customer);
        log.info("Customer created: {}", customerId);
        return customer;
    }

    public Customer getCustomer(String customerId) {
        log.debug("Fetching customer: {}", customerId);
        Customer customer = customersById.get(customerId);
        if (customer == null) {
            log.warn("Customer not found: {}", customerId);
            throw new CustomerNotFoundException(customerId);
        }
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return customersById.values().stream()
                .sorted(Comparator.comparing(Customer::getCustomerId))
                .toList();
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

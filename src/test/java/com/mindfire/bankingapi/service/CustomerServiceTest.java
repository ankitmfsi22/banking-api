package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.dto.CreateCustomerRequest;
import com.mindfire.bankingapi.exception.CustomerNotFoundException;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Customer;
import com.mindfire.bankingapi.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomer_savesAndReturnsCustomer() {
        CreateCustomerRequest request = new CreateCustomerRequest("Ankit", "Ankit@Gmail.com", "9876543210");
        when(customerRepository.existsByEmail("ankit@gmail.com")).thenReturn(false);
        when(customerRepository.nextCustomerId()).thenReturn("CUST1001");

        Customer customer = customerService.createCustomer(request);

        assertEquals("CUST1001", customer.getCustomerId());
        assertEquals("ankit@gmail.com", customer.getEmail());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_throwsWhenEmailIsInvalid() {
        CreateCustomerRequest request = new CreateCustomerRequest("Ankit", "ankit@gmail", "9876543210");

        assertThrows(InvalidRequestException.class, () -> customerService.createCustomer(request));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomer_throwsWhenEmailAlreadyExists() {
        CreateCustomerRequest request = new CreateCustomerRequest("Ankit", "ankit@gmail.com", "9876543210");
        when(customerRepository.existsByEmail("ankit@gmail.com")).thenReturn(true);

        assertThrows(InvalidRequestException.class, () -> customerService.createCustomer(request));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomer_throwsWhenNotFound() {
        when(customerRepository.findById("CUST9999")).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomer("CUST9999"));
    }
}
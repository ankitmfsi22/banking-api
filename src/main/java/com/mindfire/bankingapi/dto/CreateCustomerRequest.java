package com.mindfire.bankingapi.dto;

public record CreateCustomerRequest(String name, String email, String phone) {
}
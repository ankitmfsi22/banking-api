package com.mindfire.bankingapi.dto;

import com.mindfire.bankingapi.model.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(String customerId, AccountType accountType, BigDecimal initialDeposit) {
}

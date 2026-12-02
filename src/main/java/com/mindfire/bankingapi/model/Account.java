package com.mindfire.bankingapi.model;

import java.math.BigDecimal;

public class Account {
    private final String accountNumber;
    private final String customerId;
    private final AccountType accountType;
    private final BigDecimal balance;

    public Account(String accountNumber, String customerId, AccountType accountType, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
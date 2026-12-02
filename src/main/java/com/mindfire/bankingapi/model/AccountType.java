package com.mindfire.bankingapi.model;

import java.math.BigDecimal;

public enum AccountType {
    SAVINGS(new BigDecimal("1000")),
    CURRENT(BigDecimal.ZERO);

    private final BigDecimal minimumBalance;

    AccountType(BigDecimal minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }
}
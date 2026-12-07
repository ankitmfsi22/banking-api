package com.mindfire.bankingapi.config;

import com.mindfire.bankingapi.model.AccountType;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "bank")
public record BankProperties(
        String name,
        String welcomeMessage,
        BigDecimal savingsMinimumBalance,
        BigDecimal currentMinimumBalance,
        BigDecimal maxTransferAmount
) {
    public BigDecimal minimumBalanceFor(AccountType accountType) {
        return accountType == AccountType.SAVINGS ? savingsMinimumBalance : currentMinimumBalance;
    }
}
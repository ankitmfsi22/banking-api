package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.config.BankProperties;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    private final BankProperties bankProperties;

    public GreetingService(BankProperties bankProperties) {
        this.bankProperties = bankProperties;
    }

    public String getWelcomeMessage() {
        return bankProperties.welcomeMessage();
    }

    public String getBankInfo() {
        return bankProperties.name()
                + " | Savings minimum balance: INR " + bankProperties.savingsMinimumBalance()
                + " | Max transfer amount: INR " + bankProperties.maxTransferAmount();
    }
}

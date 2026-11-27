package com.mindfire.bankingapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    private final String bankName;
    private final String welcomeMessage;
    private final int savingsMinimumBalance;

    public GreetingService(@Value("${bank.name}") String bankName,
                           @Value("${bank.welcome-message}") String welcomeMessage,
                           @Value("${bank.savings.minimum-balance}") int savingsMinimumBalance) {
        this.bankName = bankName;
        this.welcomeMessage = welcomeMessage;
        this.savingsMinimumBalance = savingsMinimumBalance;
    }

    public String getWelcomeMessage() {
        return welcomeMessage;
    }

    public String getBankInfo() {
        return bankName + " | Savings minimum balance: INR " + savingsMinimumBalance;
    }
}

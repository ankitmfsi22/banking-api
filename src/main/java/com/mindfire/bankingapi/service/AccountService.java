package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.config.BankProperties;
import com.mindfire.bankingapi.dto.CreateAccountRequest;
import com.mindfire.bankingapi.dto.TransferRequest;
import com.mindfire.bankingapi.dto.TransferResponse;
import com.mindfire.bankingapi.exception.AccountNotFoundException;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Account;
import com.mindfire.bankingapi.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final CustomerService customerService;
    private final BankProperties bankProperties;

    public AccountService(AccountRepository accountRepository, CustomerService customerService, BankProperties bankProperties) {
        this.accountRepository = accountRepository;
        this.customerService = customerService;
        this.bankProperties = bankProperties;
    }

    public Account createAccount(CreateAccountRequest request) {
        if (request.accountType() == null) {
            throw new InvalidRequestException("Account type is required");
        }
        if (request.initialDeposit() == null) {
            throw new InvalidRequestException("Initial deposit is required");
        }

        customerService.getCustomer(request.customerId());

        BigDecimal minimumBalance = bankProperties.minimumBalanceFor(request.accountType());
        if (request.initialDeposit().compareTo(minimumBalance) < 0) {
            throw new InvalidRequestException("Initial deposit must be at least INR " + minimumBalance);
        }

        String accountNumber = accountRepository.nextAccountNumber();
        Account account = new Account(accountNumber, request.customerId(), request.accountType(), request.initialDeposit());
        accountRepository.save(account);

        log.info("Account created: {} for customer {}", accountNumber, request.customerId());
        return account;
    }

    public Account getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("Amount must be greater than 0");
        }
        if (request.amount().compareTo(bankProperties.maxTransferAmount()) > 0) {
            throw new InvalidRequestException("Transfer amount cannot exceed INR " + bankProperties.maxTransferAmount());
        }
        if (request.fromAccount() == null || request.fromAccount().equals(request.toAccount())) {
            throw new InvalidRequestException("Source and destination account must be different");
        }

        Account fromAccount = getAccount(request.fromAccount());
        getAccount(request.toAccount());

        BigDecimal minimumBalance = bankProperties.minimumBalanceFor(fromAccount.getAccountType());
        int updatedRows = accountRepository.debit(fromAccount.getAccountNumber(), request.amount(), minimumBalance);
        if (updatedRows == 0) {
            log.warn("Insufficient balance in account {}", fromAccount.getAccountNumber());
            throw new InvalidRequestException("Insufficient balance");
        }

        accountRepository.credit(request.toAccount(), request.amount());

        log.info("Transfer of {} from {} to {} completed", request.amount(), request.fromAccount(), request.toAccount());
        return new TransferResponse(request.fromAccount(), request.toAccount(), request.amount(), "SUCCESS");
    }
}


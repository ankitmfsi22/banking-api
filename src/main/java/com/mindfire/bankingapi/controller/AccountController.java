package com.mindfire.bankingapi.controller;

import com.mindfire.bankingapi.dto.AmountRequest;
import com.mindfire.bankingapi.dto.CreateAccountRequest;
import com.mindfire.bankingapi.dto.TransferRequest;
import com.mindfire.bankingapi.dto.TransferResponse;
import com.mindfire.bankingapi.model.Account;
import com.mindfire.bankingapi.model.Transaction;
import com.mindfire.bankingapi.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody CreateAccountRequest request) {
        Account account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @GetMapping("/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {
        return accountService.getAccount(accountNumber);
    }

    /**
     *
     * @param accountNumber
     * @param request
     * @return
     */
    @PostMapping("/{accountNumber}/deposit")
    public Transaction deposit(@PathVariable String accountNumber, @RequestBody AmountRequest request) {
        return accountService.deposit(accountNumber, request.amount());
    }

    @PostMapping("/{accountNumber}/withdraw")
    public Transaction withdraw(@PathVariable String accountNumber, @RequestBody AmountRequest request) {
        return accountService.withdraw(accountNumber, request.amount());
    }

    @GetMapping("/{accountNumber}/transactions")
    public List<Transaction> getTransactionHistory(@PathVariable String accountNumber) {
        return accountService.getTransactionHistory(accountNumber);
    }

    @PostMapping("/transfer")
    public TransferResponse transfer(@RequestBody TransferRequest request) {
        return accountService.transfer(request);
    }
}

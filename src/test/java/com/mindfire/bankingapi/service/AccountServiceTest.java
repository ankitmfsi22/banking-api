package com.mindfire.bankingapi.service;

import com.mindfire.bankingapi.config.BankProperties;
import com.mindfire.bankingapi.dto.CreateAccountRequest;
import com.mindfire.bankingapi.dto.TransferRequest;
import com.mindfire.bankingapi.dto.TransferResponse;
import com.mindfire.bankingapi.exception.InvalidRequestException;
import com.mindfire.bankingapi.model.Account;
import com.mindfire.bankingapi.model.AccountType;
import com.mindfire.bankingapi.model.Transaction;
import com.mindfire.bankingapi.repository.AccountRepository;
import com.mindfire.bankingapi.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerService customerService;

    private AccountService accountService;

    private final Account savingsAccount = new Account("10001", "CUST1001", AccountType.SAVINGS, new BigDecimal("10000"));
    private final Account currentAccount = new Account("10002", "CUST1001", AccountType.CURRENT, new BigDecimal("2000"));

    @BeforeEach
    void setUp() {
        BankProperties bankProperties = new BankProperties(
                "Mindfire Bank",
                "Welcome",
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                new BigDecimal("100000")
        );
        accountService = new AccountService(accountRepository, transactionRepository, customerService, bankProperties);
    }

    @Test
    void transfer_debitsCreditsAndRecordsTransaction() {
        TransferRequest request = new TransferRequest("10001", "10002", new BigDecimal("1000"));
        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.findByAccountNumber("10002")).thenReturn(Optional.of(currentAccount));
        when(accountRepository.debit("10001", new BigDecimal("1000"), new BigDecimal("1000"))).thenReturn(1);
        when(transactionRepository.nextTransactionId()).thenReturn("TXN1001");

        TransferResponse response = accountService.transfer(request);

        assertEquals("SUCCESS", response.status());
        assertEquals("TXN1001", response.transactionId());
        verify(accountRepository).credit("10002", new BigDecimal("1000"));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transfer_throwsAndDoesNotCreditWhenBalanceIsLow() {
        TransferRequest request = new TransferRequest("10001", "10002", new BigDecimal("50000"));
        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.findByAccountNumber("10002")).thenReturn(Optional.of(currentAccount));
        when(accountRepository.debit("10001", new BigDecimal("50000"), new BigDecimal("1000"))).thenReturn(0);

        assertThrows(InvalidRequestException.class, () -> accountService.transfer(request));
        verify(accountRepository, never()).credit(anyString(), any(BigDecimal.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transfer_throwsWhenSourceAndDestinationAreSame() {
        TransferRequest request = new TransferRequest("10001", "10001", new BigDecimal("100"));

        assertThrows(InvalidRequestException.class, () -> accountService.transfer(request));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_throwsWhenAmountExceedsMaxLimit() {
        TransferRequest request = new TransferRequest("10001", "10002", new BigDecimal("200000"));

        assertThrows(InvalidRequestException.class, () -> accountService.transfer(request));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void withdraw_throwsWhenBalanceGoesBelowMinimum() {
        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.debit("10001", new BigDecimal("9500"), new BigDecimal("1000"))).thenReturn(0);

        assertThrows(InvalidRequestException.class, () -> accountService.withdraw("10001", new BigDecimal("9500")));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void createAccount_throwsWhenSavingsDepositIsBelowMinimum() {
        CreateAccountRequest request = new CreateAccountRequest("CUST1001", AccountType.SAVINGS, new BigDecimal("500"));

        assertThrows(InvalidRequestException.class, () -> accountService.createAccount(request));
        verify(accountRepository, never()).save(any(Account.class));
    }
}

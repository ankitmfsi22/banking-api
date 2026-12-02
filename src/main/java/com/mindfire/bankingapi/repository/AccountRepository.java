package com.mindfire.bankingapi.repository;

import com.mindfire.bankingapi.model.Account;
import com.mindfire.bankingapi.model.AccountType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Account> accountRowMapper = (resultSet, rowNumber) -> new Account(
            resultSet.getString("account_number"),
            resultSet.getString("customer_id"),
            AccountType.valueOf(resultSet.getString("account_type")),
            resultSet.getBigDecimal("balance")
    );

    public AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextAccountNumber() {
        Long nextValue = jdbcTemplate.queryForObject("SELECT NEXT VALUE FOR account_seq", Long.class);
        return String.valueOf(nextValue);
    }

    public void save(Account account) {
        jdbcTemplate.update(
                "INSERT INTO accounts (account_number, customer_id, account_type, balance) VALUES (?, ?, ?, ?)",
                account.getAccountNumber(),
                account.getCustomerId(),
                account.getAccountType().name(),
                account.getBalance()
        );
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        List<Account> accounts = jdbcTemplate.query(
                "SELECT account_number, customer_id, account_type, balance FROM accounts WHERE account_number = ?",
                accountRowMapper,
                accountNumber
        );
        return accounts.stream().findFirst();
    }

    public int debit(String accountNumber, BigDecimal amount, BigDecimal minimumBalance) {
        return jdbcTemplate.update(
                "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND balance - ? >= ?",
                amount,
                accountNumber,
                amount,
                minimumBalance
        );
    }

    public void credit(String accountNumber, BigDecimal amount) {
        jdbcTemplate.update(
                "UPDATE accounts SET balance = balance + ? WHERE account_number = ?",
                amount,
                accountNumber
        );
    }
}



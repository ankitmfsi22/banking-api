package com.mindfire.bankingapi.repository;

import com.mindfire.bankingapi.model.Transaction;
import com.mindfire.bankingapi.model.TransactionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TransactionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Transaction> transactionRowMapper = (resultSet, rowNumber) -> new Transaction(
            resultSet.getString("transaction_id"),
            TransactionType.valueOf(resultSet.getString("transaction_type")),
            resultSet.getString("from_account"),
            resultSet.getString("to_account"),
            resultSet.getBigDecimal("amount"),
            resultSet.getObject("created_at", LocalDateTime.class)
    );

    public TransactionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextTransactionId() {
        Long nextValue = jdbcTemplate.queryForObject("SELECT NEXT VALUE FOR transaction_seq", Long.class);
        return "TXN" + nextValue;
    }

    public void save(Transaction transaction) {
        jdbcTemplate.update(
                "INSERT INTO transactions (transaction_id, transaction_type, from_account, to_account, amount, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                transaction.getTransactionId(),
                transaction.getTransactionType().name(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getAmount(),
                transaction.getCreatedAt()
        );
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        return jdbcTemplate.query(
                "SELECT transaction_id, transaction_type, from_account, to_account, amount, created_at FROM transactions WHERE from_account = ? OR to_account = ? ORDER BY created_at, transaction_id",
                transactionRowMapper,
                accountNumber,
                accountNumber
        );
    }
}

package com.mindfire.bankingapi.repository;

import com.mindfire.bankingapi.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Customer> customerRowMapper = (resultSet, rowNumber) -> new Customer(
            resultSet.getString("customer_id"),
            resultSet.getString("name"),
            resultSet.getString("email"),
            resultSet.getString("phone")
    );

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextCustomerId() {
        Long nextValue = jdbcTemplate.queryForObject("SELECT NEXT VALUE FOR customer_seq", Long.class);
        return "CUST" + nextValue;
    }

    public void save(Customer customer) {
        jdbcTemplate.update(
                "INSERT INTO customers (customer_id, name, email, phone) VALUES (?, ?, ?, ?)",
                customer.getCustomerId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone()
        );
    }

    public Optional<Customer> findById(String customerId) {
        List<Customer> customers = jdbcTemplate.query(
                "SELECT customer_id, name, email, phone FROM customers WHERE customer_id = ?",
                customerRowMapper,
                customerId
        );
        return customers.stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE email = ?",
                Integer.class,
                email
        );
        return count != null && count > 0;
    }

    public List<Customer> findAll() {
        return jdbcTemplate.query(
                "SELECT customer_id, name, email, phone FROM customers ORDER BY customer_id",
                customerRowMapper
        );
    }
    public int update(String customerId, String name, String phone) {
        return jdbcTemplate.update(
                "UPDATE customers SET name = ?, phone = ? WHERE customer_id = ?",
                name,
                phone,
                customerId
        );
    }

    public int deleteById(String customerId) {
        return jdbcTemplate.update("DELETE FROM customers WHERE customer_id = ?", customerId);
    }
}

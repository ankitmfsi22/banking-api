CREATE SEQUENCE IF NOT EXISTS customer_seq START WITH 1001;

CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(20) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(15)  NOT NULL
    );

CREATE SEQUENCE IF NOT EXISTS account_seq START WITH 10001;

CREATE TABLE IF NOT EXISTS accounts (
                                        account_number VARCHAR(20) PRIMARY KEY,
    customer_id    VARCHAR(20) NOT NULL,
    account_type   VARCHAR(20) NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
    );
CREATE SEQUENCE IF NOT EXISTS transaction_seq START WITH 1001;

CREATE TABLE IF NOT EXISTS transactions (
                                            transaction_id   VARCHAR(20) PRIMARY KEY,
    transaction_type VARCHAR(20) NOT NULL,
    from_account     VARCHAR(20),
    to_account       VARCHAR(20),
    amount           DECIMAL(15, 2) NOT NULL,
    created_at       TIMESTAMP NOT NULL,
    FOREIGN KEY (from_account) REFERENCES accounts (account_number),
    FOREIGN KEY (to_account) REFERENCES accounts (account_number)
    );

CREATE INDEX IF NOT EXISTS idx_transactions_from ON transactions (from_account);
CREATE INDEX IF NOT EXISTS idx_transactions_to ON transactions (to_account);
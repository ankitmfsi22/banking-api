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
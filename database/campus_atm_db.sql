
CREATE DATABASE IF NOT EXISTS campus_atm_db;

USE campus_atm_db;

-- Create accounts table
CREATE TABLE accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (balance >= 0)
) ENGINE=InnoDB;

-- Create transactions table
CREATE TABLE transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- Insert fictional test accounts
INSERT INTO accounts
(account_number, customer_name, pin_hash, balance)
VALUES
('100001', 'Alice Smith', SHA2('1234', 256), 1000.00),
('100002', 'John Brown', SHA2('5678', 256), 500.00);

-- Verify accounts
SELECT account_id, account_number, customer_name, balance
FROM accounts;

-- Verify transactions table
SELECT * FROM transactions;

USE campus_atm_db;

SELECT account_id, account_number,
       customer_name, balance
FROM accounts;

SELECT * FROM transactions
ORDER BY transaction_id DESC;

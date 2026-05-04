-- Create database
CREATE DATABASE IF NOT EXISTS bank_db;
USE bank_db;

-- Client tables
CREATE TABLE customer (
                          ucn_client_id VARCHAR(10) PRIMARY KEY,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL
);

CREATE TABLE merchant (
                          eik_client_id VARCHAR(13) PRIMARY KEY,
                          company_name VARCHAR(200) NOT NULL,
                          representative_first_name VARCHAR(100) NOT NULL,
                          representative_last_name VARCHAR(100) NOT NULL
);

CREATE TABLE employee (
                          id INT PRIMARY KEY AUTO_INCREMENT,
                          ucn VARCHAR(10) UNIQUE NOT NULL,
                          email VARCHAR(100) UNIQUE NOT NULL,
                          password VARCHAR(255) NOT NULL,
                          role ENUM('ADMIN', 'LOAN_OFFICER', 'MANAGER') NOT NULL
);

-- Account table
CREATE TABLE account (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         client_id VARCHAR(13) NOT NULL COMMENT 'Can be ucn_client_id or eik_client_id',
                         iban VARCHAR(34) UNIQUE NOT NULL,
                         balance DECIMAL(19,2) DEFAULT 0.00,
                         status ENUM('ACTIVE', 'CLOSED') DEFAULT 'ACTIVE',
                         type ENUM('CHECKING', 'SAVINGS', 'BUSINESS') NOT NULL
);

-- Loan type table
CREATE TABLE loan_type (
                           id INT PRIMARY KEY AUTO_INCREMENT,
                           name VARCHAR(50) NOT NULL UNIQUE,
                           interest_rate DECIMAL(5,2) NOT NULL,
                           max_term_months INT NOT NULL,
                           max_amount DECIMAL(19,2) NOT NULL
);

-- Loan table
CREATE TABLE loan (
                      id INT PRIMARY KEY AUTO_INCREMENT,
                      type_id INT NOT NULL,
                      client_id VARCHAR(13) NOT NULL,
                      account_id INT NOT NULL,
                      reviewed_by INT,
                      initial_amount DECIMAL(19,2) NOT NULL,
                      term_months INT NOT NULL,
                      start_date DATE NOT NULL,
                      status ENUM('PENDING', 'ACTIVE', 'PAID_OFF', 'DEFAULTED') DEFAULT 'PENDING',
                      monthly_payment DECIMAL(19,2) NOT NULL,
                      remaining_amount DECIMAL(19,2) NOT NULL,
                      paid_installments INT DEFAULT 0,
                      FOREIGN KEY (type_id) REFERENCES loan_type(id),
                      FOREIGN KEY (account_id) REFERENCES account(id),
                      FOREIGN KEY (reviewed_by) REFERENCES employee(id)
);

-- Repayment table
CREATE TABLE repayment (
                           id INT PRIMARY KEY AUTO_INCREMENT,
                           loan_id INT NOT NULL,
                           due_date DATE NOT NULL,
                           payment_date TIMESTAMP NULL,
                           actual_payment_amount DECIMAL(19,2) NULL,
                           expected_payment_amount DECIMAL(19,2) NOT NULL,
                           actual_interest_amount DECIMAL(19,2) NULL,
                           expected_interest_amount DECIMAL(19,2) NOT NULL,
                           actual_principal_amount DECIMAL(19,2) NULL,
                           expected_principal_amount DECIMAL(19,2) NOT NULL,
                           expected_remaining_to_pay DECIMAL(19,2) NOT NULL,
                           actual_remaining_to_pay DECIMAL(19,2) NULL,
                           month_number INT NOT NULL,
                           status ENUM('PENDING', 'PAID', 'OVERDUE') DEFAULT 'PENDING',
                           FOREIGN KEY (loan_id) REFERENCES loan(id)
);

-- Insert default loan types
INSERT INTO loan_type (name, interest_rate, max_term_months, max_amount) VALUES
                                                                             ('Consumer Loan', 7.99, 60, 50000.00),
                                                                             ('Mortgage', 3.50, 360, 500000.00),
                                                                             ('Business Loan', 5.99, 120, 200000.00);

-- Insert sample employee
INSERT INTO employee (ucn, email, password, role) VALUES
    ('1234567890', 'admin@bank.com', 'admin', 'ADMIN');

-- Create indexes for performance
CREATE INDEX idx_account_client_id ON account(client_id);
CREATE INDEX idx_loan_client_id ON loan(client_id);
CREATE INDEX idx_loan_status ON loan(status);
CREATE INDEX idx_repayment_loan_id ON repayment(loan_id);
CREATE INDEX idx_repayment_due_date ON repayment(due_date);
CREATE INDEX idx_repayment_status ON repayment(status);
# Campus Bank — ATM Banking Simulator

## Project Overview

A desktop ATM Banking Simulator developed using JavaFX, Maven, JDBC, MySQL and Java multithreading. The application simulates banking operations for a fictional institution called Campus Bank.

**Developer:** Adetoun Janet Adewusi  
**Institution:** Centennial College

## Features

- Account number and PIN authentication
- Hashed PIN verification
- Customer dashboard with masked account number
- Balance inquiry
- Deposit and withdrawal
- Transaction history using JavaFX TableView
- Input validation
- Insufficient funds protection
- Background database operations
- Concurrent withdrawal protection
- Database commit and rollback
- Logout functionality

## Technologies Used

- Java 25
- JavaFX 25
- Apache Maven
- MySQL 8
- JDBC
- MySQL Connector/J 9.1.0
- Apache NetBeans
- MySQL Workbench

## Project Structure

```text
ATM_Banking_Simulator_Janet/
├── pom.xml
├── database/
│   └── campus_atm_db.sql
├── screenshots/
├── src/main/java/ca/campusbank/atm/
│   ├── MainApp.java
│   ├── controller/
│   │   ├── LoginController.java
│   │   └── DashboardController.java
│   ├── model/
│   │   ├── Account.java
│   │   └── BankTransaction.java
│   ├── dao/
│   │   ├── DatabaseConnection.java
│   │   ├── AccountDao.java
│   │   ├── TransactionDao.java
│   │   └── TestConnection.java
│   └── service/
│       ├── AtmService.java
│       └── ConcurrencyTest.java
└── README.md
```

## Installation and Setup

1. Install Java 25, Maven and MySQL 8.
2. Clone or download this repository.
3. Open the project in Apache NetBeans as a Maven project.
4. Execute `database/campus_atm_db.sql` in MySQL Workbench on a fresh database.
5. Configure the MySQL password using the `ATM_DB_PASSWORD` environment variable.
6. Verify the database username and connection URL in `DatabaseConnection.java`.
7. Clean and build the Maven project.
8. Run the application using:

```bash
mvn clean javafx:run
```

## Fictional Test Accounts

| Customer | Account Number | PIN | Initial Balance |
|---|---|---|---|
| Alice Smith | 100001 | 1234 | $1,000.00 |
| John Brown | 100002 | 5678 | $500.00 |

## Multithreading

JavaFX Task and background threads are used for login verification, balance retrieval, deposits, withdrawals and transaction history.

This prevents JDBC operations from blocking the JavaFX Application Thread. Action buttons are temporarily disabled during processing to prevent duplicate submissions.

## Database Integrity

The application uses JDBC transactions and `SELECT ... FOR UPDATE` to lock account records during banking operations.

The balance update and transaction history insertion are committed together. If an operation fails, the transaction is rolled back.

BigDecimal is used for accurate monetary calculations.

## Concurrency Test

Two ATM threads attempted to withdraw $400 each from an account containing $500.

| Operation | Result |
|---|---|
| Starting balance | $500.00 |
| ATM 2 withdrawal | Successful |
| ATM 1 withdrawal | Rejected — insufficient funds |
| Final balance | $100.00 |
| Test result | PASSED |

The test demonstrated that database row locking prevents concurrent withdrawals from creating a negative balance.

To repeat the test, use a fresh test database or restore the fictional test account to its original balance through a deposit.

## Verified Testing Results

| Test | Result |
|---|---|
| Database connection | Passed |
| Valid login | Passed |
| Deposit | Passed |
| Withdrawal | Passed |
| Transaction history | Passed |
| Concurrent withdrawals | Passed |
| Database balance verification | Passed |

## Screenshots

Application and database testing screenshots are stored in the `screenshots` folder.

## Learning Outcomes

This project demonstrates practical experience with JavaFX interface development, Maven dependency management, JDBC connectivity, relational databases, multithreading, concurrency control and object-oriented programming.

## Disclaimer

This application is strictly for educational purposes. All accounts and banking information are fictional. It is not connected to any real banking or payment system.
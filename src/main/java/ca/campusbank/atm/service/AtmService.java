
package ca.campusbank.atm.service;

import ca.campusbank.atm.dao.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AtmService {

    // Deposit money
    public BigDecimal deposit(int accountId, BigDecimal amount)
            throws SQLException {

        return processTransaction(
                accountId, amount, "DEPOSIT");
    }

    // Withdraw money
    public BigDecimal withdraw(int accountId, BigDecimal amount)
            throws SQLException {

        return processTransaction(
                accountId, amount, "WITHDRAWAL");
    }

    // Process banking transactions
    private BigDecimal processTransaction(
            int accountId,
            BigDecimal amount,
            String type) throws SQLException {

        // Validate amount
        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2) {

            throw new IllegalArgumentException(
                    "Enter a positive amount with up to two decimal places.");
        }

        String selectSql = """
            SELECT balance FROM accounts
            WHERE account_id = ?
            FOR UPDATE
            """;

        String updateSql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_id = ?
            """;

        String insertSql = """
            INSERT INTO transactions
            (account_id, transaction_type, amount, balance_after)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            // Start database transaction
            conn.setAutoCommit(false);

            try {

                BigDecimal currentBalance;

                // Lock the account and retrieve balance
                try (PreparedStatement stmt =
                        conn.prepareStatement(selectSql)) {

                    stmt.setInt(1, accountId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Account not found.");
                        }

                        currentBalance =
                                rs.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance;

                if (type.equals("WITHDRAWAL")) {

                    // Check available funds
                    if (amount.compareTo(currentBalance) > 0) {

                        throw new IllegalArgumentException(
                                "Insufficient funds.");
                    }

                    newBalance =
                            currentBalance.subtract(amount);

                } else {

                    newBalance =
                            currentBalance.add(amount);
                }

                // Update account balance
                try (PreparedStatement stmt =
                        conn.prepareStatement(updateSql)) {

                    stmt.setBigDecimal(1, newBalance);
                    stmt.setInt(2, accountId);

                    stmt.executeUpdate();
                }

                // Save transaction history
                try (PreparedStatement stmt =
                        conn.prepareStatement(insertSql)) {

                    stmt.setInt(1, accountId);
                    stmt.setString(2, type);
                    stmt.setBigDecimal(3, amount);
                    stmt.setBigDecimal(4, newBalance);

                    stmt.executeUpdate();
                }

                // Save both database operations
                conn.commit();

                return newBalance;

            } catch (SQLException | RuntimeException e) {

                // Undo changes if an operation fails
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}


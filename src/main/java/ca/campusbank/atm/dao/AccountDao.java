
package ca.campusbank.atm.dao;

import ca.campusbank.atm.model.Account;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDao {

    // Verify account number and PIN
    public Account login(String accountNumber, String pin)
            throws SQLException {

        String sql = """
            SELECT account_id, account_number,
                   customer_name, balance
            FROM accounts
            WHERE account_number = ?
            AND pin_hash = SHA2(?, 256)
            """;

        try (Connection conn =
                    DatabaseConnection.getConnection();
             PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);
            stmt.setString(2, pin);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return new Account(
                            rs.getInt("account_id"),
                            rs.getString("account_number"),
                            rs.getString("customer_name"),
                            rs.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }

    // Retrieve current account balance
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        String sql = """
            SELECT balance FROM accounts
            WHERE account_id = ?
            """;

        try (Connection conn =
                    DatabaseConnection.getConnection();
             PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }

        throw new SQLException("Account not found.");
    }
}

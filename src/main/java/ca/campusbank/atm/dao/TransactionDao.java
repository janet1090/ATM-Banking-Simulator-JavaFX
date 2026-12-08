
package ca.campusbank.atm.dao;

import ca.campusbank.atm.model.BankTransaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    public List<BankTransaction> getTransactions(
            int accountId) throws SQLException {

        List<BankTransaction> transactions =
                new ArrayList<>();

        String sql = """
            SELECT transaction_id, transaction_type,
                   amount, balance_after, transaction_time
            FROM transactions
            WHERE account_id = ?
            ORDER BY transaction_time DESC,
                     transaction_id DESC
            """;

        try (Connection conn =
                    DatabaseConnection.getConnection();
             PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    BankTransaction transaction =
                            new BankTransaction(
                                rs.getLong("transaction_id"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getBigDecimal("balance_after"),
                                rs.getTimestamp("transaction_time")
                                  .toLocalDateTime()
                            );

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }
}

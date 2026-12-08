
package ca.campusbank.atm.dao;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            System.out.println(
                    "Database connected successfully!");

            System.out.println(
                    "Welcome to Campus Bank!");

        } catch (SQLException e) {

            System.out.println(
                    "Database connection failed.");

            System.out.println(e.getMessage());
        }
    }
}

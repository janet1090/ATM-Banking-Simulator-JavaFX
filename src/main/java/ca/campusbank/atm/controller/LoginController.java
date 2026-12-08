
package ca.campusbank.atm.controller;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.model.Account;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {

    private final Stage stage;
    private final AccountDao accountDao = new AccountDao();

    public LoginController(Stage stage) {
        this.stage = stage;
    }

    public void showLogin() {
Label logo = new Label("\uD83C\uDFDB");

logo.setStyle(
        "-fx-font-size: 65px;"
        + "-fx-text-fill: #12355B;");
        Label title = new Label("CAMPUS BANK");
        title.setStyle(
                "-fx-font-size: 32px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #12355B;");

        Label subtitle = new Label("ATM Banking Simulator");
        subtitle.setStyle("-fx-font-size: 16px;");

        TextField accountField = new TextField();
        accountField.setPromptText("Enter account number");
        accountField.setMaxWidth(300);
        accountField.setPrefHeight(40);

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter PIN");
        pinField.setMaxWidth(300);
        pinField.setPrefHeight(40);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(300);
        loginButton.setPrefHeight(40);

        loginButton.setStyle(
                "-fx-background-color: #12355B;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 6;");

        Label status = new Label();
        status.setWrapText(true);

        ProgressIndicator progress = new ProgressIndicator();
        progress.setMaxSize(35, 35);
        progress.setVisible(false);

        Label footer = new Label(
                "Educational Simulation Only");
        footer.setStyle("-fx-text-fill: #777777;");

        loginButton.setOnAction(event -> {

            String accountNumber =
                    accountField.getText().trim();

            String pin = pinField.getText();

            // Input validation
            if (accountNumber.isEmpty() || pin.isEmpty()) {

                status.setText(
                        "Please enter account number and PIN.");

                status.setStyle("-fx-text-fill: red;");
                return;
            }

            loginButton.setDisable(true);
            accountField.setDisable(true);
            pinField.setDisable(true);
            progress.setVisible(true);

            status.setText("Processing login...");
            status.setStyle("-fx-text-fill: #12355B;");

            // Run JDBC operation in background
            Task<Account> loginTask = new Task<>() {

                @Override
                protected Account call() throws Exception {

                    return accountDao.login(
                            accountNumber, pin);
                }
            };

            // Successful background operation
            loginTask.setOnSucceeded(e -> {

                loginButton.setDisable(false);
                accountField.setDisable(false);
                pinField.setDisable(false);
                progress.setVisible(false);
                pinField.clear();

                Account account = loginTask.getValue();

               if (account != null) {

    DashboardController dashboard =
            new DashboardController(stage, account);

    dashboard.showDashboard();

} else {

                    status.setText(
                            "Invalid account number or PIN.");

                    status.setStyle("-fx-text-fill: red;");
                }
            });

            // Handle database errors
            loginTask.setOnFailed(e -> {

                loginButton.setDisable(false);
                accountField.setDisable(false);
                pinField.setDisable(false);
                progress.setVisible(false);
                pinField.clear();

                status.setText(
                        "Unable to connect to the database.");

                status.setStyle("-fx-text-fill: red;");
            });

            Thread thread = new Thread(loginTask);
            thread.setDaemon(true);
            thread.start();
        });

        VBox root = new VBox(
                15,
                logo,
                title,
                subtitle,
                accountField,
                pinField,
                loginButton,
                progress,
                status,
                footer
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F0F4F8;");

        Scene scene = new Scene(root, 500, 600);

        stage.setScene(scene);
        stage.centerOnScreen();
    }
}


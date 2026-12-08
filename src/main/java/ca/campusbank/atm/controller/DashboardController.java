
package ca.campusbank.atm.controller;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.dao.TransactionDao;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DashboardController {

    private final Stage stage;
    private final Account account;

    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final AtmService atmService = new AtmService();

    private final Label balanceLabel = new Label();
    private final Label status = new Label();
    private final TextField amountField = new TextField();
    private final ProgressIndicator progress = new ProgressIndicator();

    private final TableView<BankTransaction> table =
            new TableView<>();

    private final Button depositButton = new Button("Deposit");
    private final Button withdrawButton = new Button("Withdraw");
    private final Button refreshButton = new Button("Refresh Balance");
    private final Button historyButton = new Button("Transaction History");
    private final Button logoutButton = new Button("Logout");

    public DashboardController(Stage stage, Account account) {
        this.stage = stage;
        this.account = account;
    }

    public void showDashboard() {

        // Header
        Label title = new Label("🏛 CAMPUS BANK");

        title.setStyle(
                "-fx-font-size: 26px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        styleButton(logoutButton, "#B91C1C");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                15, title, spacer, logoutButton);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #12355B;");

        // Customer information
        Label welcome = new Label(
                "Welcome, " + account.getCustomerName());

        welcome.setStyle(
                "-fx-font-size: 23px;"
                + "-fx-font-weight: bold;");

        String number = account.getAccountNumber();

        Label accountNumber = new Label(
                "Account: ****" +
                number.substring(Math.max(0, number.length() - 4)));

        // Balance card
        Label balanceTitle = new Label("AVAILABLE BALANCE");

        balanceTitle.setStyle("-fx-text-fill: white;");

        balanceLabel.setStyle(
                "-fx-font-size: 36px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        updateBalance(account.getBalance());

        VBox balanceCard = new VBox(
                10, balanceTitle, balanceLabel);

        balanceCard.setPadding(new Insets(25));

        balanceCard.setStyle(
                "-fx-background-color: #12355B;"
                + "-fx-background-radius: 12;");

        // Transaction controls
        Label amountLabel = new Label("Transaction Amount ($)");

        amountLabel.setStyle("-fx-font-weight: bold;");

        amountField.setPromptText("Enter amount, e.g. 50.00");
        amountField.setPrefHeight(40);

        styleButton(depositButton, "#15803D");
        styleButton(withdrawButton, "#B91C1C");
        styleButton(refreshButton, "#12355B");
        styleButton(historyButton, "#12355B");

        HBox actions = new HBox(
                10, depositButton, withdrawButton,
                refreshButton, historyButton);

        actions.setAlignment(Pos.CENTER_LEFT);

        // Transaction history table
        Label historyTitle = new Label("Transaction History");

        historyTitle.setStyle(
                "-fx-font-size: 20px;"
                + "-fx-font-weight: bold;");

        TableColumn<BankTransaction, Long> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionId"));

        TableColumn<BankTransaction, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionType"));

        TableColumn<BankTransaction, BigDecimal> amountColumn =
                new TableColumn<>("Amount ($)");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount"));

        TableColumn<BankTransaction, BigDecimal> balanceColumn =
                new TableColumn<>("Balance After ($)");

        balanceColumn.setCellValueFactory(
                new PropertyValueFactory<>("balanceAfter"));

        TableColumn<BankTransaction, java.time.LocalDateTime>
                dateColumn = new TableColumn<>("Date / Time");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionTime"));

        table.getColumns().add(idColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(balanceColumn);
        table.getColumns().add(dateColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPlaceholder(
                new Label("No transactions available."));

        table.setPrefHeight(240);

        progress.setMaxSize(25, 25);
        progress.setVisible(false);

        status.setWrapText(true);

        HBox statusBox = new HBox(10, progress, status);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        // Button events
        depositButton.setOnAction(e -> processAmount(true));

        withdrawButton.setOnAction(e -> processAmount(false));

        refreshButton.setOnAction(e -> refreshBalance());

        historyButton.setOnAction(e -> loadHistory());

        logoutButton.setOnAction(e ->
                new LoginController(stage).showLogin());

        // Main layout
        VBox content = new VBox(
                15,
                welcome,
                accountNumber,
                balanceCard,
                amountLabel,
                amountField,
                actions,
                historyTitle,
                table,
                statusBox
        );

        content.setPadding(new Insets(25));

        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane root = new BorderPane();

        root.setTop(header);
        root.setCenter(content);

        root.setStyle("-fx-background-color: #F0F4F8;");

        stage.setScene(new Scene(root, 950, 750));
        stage.centerOnScreen();

        loadHistory();
    }

    // Button styling
    private void styleButton(Button button, String color) {

        button.setPrefHeight(40);

        button.setStyle(
                "-fx-background-color: " + color + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18;"
                + "-fx-background-radius: 6;");
    }

    // Update displayed balance
    private void updateBalance(BigDecimal balance) {

        account.setBalance(balance);

        balanceLabel.setText(
                String.format("$%,.2f", balance));
    }

    // Validate and process deposit or withdrawal
    private void processAmount(boolean deposit) {

        BigDecimal amount;

        try {

            String input = amountField.getText().trim();

            if (!input.matches("\\d+(\\.\\d{1,2})?")) {

                throw new NumberFormatException();
            }

            amount = new BigDecimal(input);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showStatus(
                    "Enter a positive amount with up to two decimal places.",
                    false);

            return;
        }

        runTask(() -> {

            if (deposit) {

                return atmService.deposit(
                        account.getAccountId(), amount);

            } else {

                return atmService.withdraw(
                        account.getAccountId(), amount);
            }

        }, newBalance -> {

            updateBalance(newBalance);

            amountField.clear();

            String message = deposit
                    ? "Deposit successful!"
                    : "Withdrawal successful!";

            loadHistory(message);
        });
    }

    // Refresh balance from database
    private void refreshBalance() {

        runTask(
                () -> accountDao.getBalance(account.getAccountId()),

                balance -> {

                    updateBalance(balance);

                    showStatus("Balance refreshed.", true);
                }
        );
    }

    // Load transaction history
    private void loadHistory() {

        loadHistory("Transaction history loaded.");
    }

    private void loadHistory(String message) {

        runTask(
                () -> transactionDao.getTransactions(
                        account.getAccountId()),

                transactions -> {

                    table.getItems().setAll(transactions);

                    showStatus(message, true);
                }
        );
    }

    // Reusable background task
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        setBusy(true);

        status.setText("Processing...");
        status.setStyle("-fx-text-fill: #12355B;");

        Task<T> task = new Task<>() {

            @Override
            protected T call() throws Exception {

                return operation.call();
            }
        };

        task.setOnSucceeded(e -> {

            setBusy(false);

            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(e -> {

            setBusy(false);

            Throwable error = task.getException();

            if (error instanceof IllegalArgumentException) {

                showStatus(error.getMessage(), false);

            } else {

                showStatus(
                        "Database operation failed. Please try again.",
                        false);
            }
        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);
        thread.start();
    }

    // Prevent duplicate requests
    private void setBusy(boolean busy) {

        depositButton.setDisable(busy);
        withdrawButton.setDisable(busy);
        refreshButton.setDisable(busy);
        historyButton.setDisable(busy);
        logoutButton.setDisable(busy);
        amountField.setDisable(busy);

        progress.setVisible(busy);
    }

    // Display success or error
    private void showStatus(String message, boolean success) {

        status.setText(message);

        status.setStyle(success
                ? "-fx-text-fill: green;"
                : "-fx-text-fill: red;");
    }
}

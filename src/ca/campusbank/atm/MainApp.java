package ca.campusbank.atm;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** All UI is created in Java. No FXML and no Maven. */
public final class MainApp extends Application {
    private final AtmService service = new AtmService();
    private Stage stage;
    private Account account;
    private Label status;
    private ProgressIndicator progress;
    private boolean busy;
    private long screenVersion;
    private final String buttonStyle = "-fx-background-color:#163e68;-fx-text-fill:white;-fx-font-weight:bold;";

    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Campus Bank | ATM Simulator");
        showLogin();
        stage.show();
    }

    private VBox page(String heading) {
        screenVersion++;
        busy = false;
        Label title = new Label(heading);
        title.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#163e68;");
        status = new Label("Ready");
        status.setWrapText(true);
        progress = new ProgressIndicator();
        progress.setPrefSize(22, 22);
        progress.setVisible(false);
        VBox root = new VBox(15, title);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color:#f4f7fb;");
        return root;
    }

    private void show(VBox root, int width, int height) {
        root.getChildren().addAll(new Separator(), new HBox(10, progress, status));
        stage.setScene(new Scene(root, width, height));
    }

    private Button button(String name) {
        Button result = new Button(name);
        result.setStyle(buttonStyle);
        return result;
    }

    /** A single Task lifecycle manages success, failure, progress and button state. */
    private <T> void execute(Task<T> task, Consumer<T> onSuccess, Button... controls) {
        if (busy) return;
        busy = true;
        long requestScreen = screenVersion;
        progress.setVisible(true);
        status.setText("Processing...");
        for (Button control : controls) control.setDisable(true);
        task.setOnSucceeded(event -> {
            if (requestScreen != screenVersion) return;
            busy = false;
            progress.setVisible(false);
            for (Button control : controls) control.setDisable(false);
            status.setText("Successful");
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            if (requestScreen != screenVersion) return;
            busy = false;
            progress.setVisible(false);
            for (Button control : controls) control.setDisable(false);
            Throwable failure = task.getException();
            if (failure instanceof java.sql.SQLException) {
                status.setText("Database operation failed. Check MySQL connection and try again.");
            } else {
                status.setText("Failed: " + (failure.getMessage() == null ? "Unexpected error" : failure.getMessage()));
            }
        });
        Thread worker = new Thread(task, "atm-database-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void showLogin() {
        account = null;
        VBox root = page("Campus Bank — Login");
        status.setText("Enter fictional sample account credentials.");
        TextField number = new TextField();
        number.setPromptText("Account number");
        PasswordField pin = new PasswordField();
        pin.setPromptText("PIN");
        Button login = button("Login");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(event -> {
            String accountNumber = number.getText().trim();
            String enteredPin = pin.getText();
            if (accountNumber.isBlank() || enteredPin.isBlank()) {
                status.setText("Enter account number and PIN.");
                return;
            }
            Task<Account> task = new Task<>() {
                @Override protected Account call() throws Exception {
                    return service.login(accountNumber, enteredPin);
                }
            };
            execute(task, result -> { account = result; showDashboard(); }, login);
        });
        root.getChildren().addAll(new Label("Account Number"), number, new Label("PIN"), pin, login);
        show(root, 470, 370);
    }

    private void showDashboard() {
        VBox root = page("Campus Bank — Dashboard");
        int id = account.getAccountId();
        String number = account.getAccountNumber();
        Label welcome = new Label("Welcome, " + account.getCustomerName() + " | Account: ****" + number.substring(Math.max(0, number.length() - 4)));
        Label balance = new Label("Balance: loading...");
        balance.setStyle("-fx-font-size:21px;-fx-font-weight:bold;");
        TextField amount = new TextField();
        amount.setPromptText("e.g. 50.00");
        Button deposit = button("Deposit");
        Button withdraw = button("Withdraw");
        Button refresh = button("Refresh Balance");
        Button history = button("Transaction History");
        Button logout = button("Logout");
        Button[] all = {deposit, withdraw, refresh, history, logout};
        Runnable loadBalance = () -> {
            Task<BigDecimal> task = new Task<>() {
                @Override protected BigDecimal call() throws Exception { return service.balance(id); }
            };
            execute(task, result -> {
                balance.setText("Balance: $" + result.toPlainString());
                status.setText("Balance refreshed.");
            }, all);
        };
        deposit.setOnAction(event -> changeMoney(id, amount, balance, false, all));
        withdraw.setOnAction(event -> changeMoney(id, amount, balance, true, all));
        refresh.setOnAction(event -> loadBalance.run());
        history.setOnAction(event -> { if (!busy) showHistory(); });
        logout.setOnAction(event -> { if (!busy) showLogin(); });
        root.getChildren().addAll(welcome, balance, new Label("Transaction Amount (CAD)"), amount,
                new HBox(10, deposit, withdraw), new HBox(10, refresh, history, logout));
        show(root, 730, 355);
        loadBalance.run();
    }

    private void changeMoney(int id, TextField input, Label balance, boolean withdrawal, Button[] controls) {
        BigDecimal amount;
        try { amount = AtmService.parseAmount(input.getText()); }
        catch (IllegalArgumentException ex) { status.setText(ex.getMessage()); return; }
        Task<BigDecimal> task = new Task<>() {
            @Override protected BigDecimal call() throws Exception { return service.change(id, amount, withdrawal); }
        };
        execute(task, result -> {
            balance.setText("Balance: $" + result.toPlainString());
            status.setText((withdrawal ? "Withdrawal" : "Deposit") + " successful: $" + amount.toPlainString());
            input.clear();
        }, controls);
    }

    private void showHistory() {
        VBox root = page("Transaction History");
        int id = account.getAccountId();
        TableView<BankTransaction> table = new TableView<>();
        TableColumn<BankTransaction, Long> transactionId = new TableColumn<>("ID");
        transactionId.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getTransactionId()));
        TableColumn<BankTransaction, String> date = new TableColumn<>("Date / Time");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        date.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getTransactionTime().format(formatter)));
        TableColumn<BankTransaction, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getTransactionType()));
        TableColumn<BankTransaction, String> amount = new TableColumn<>("Amount");
        amount.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getAmount().toPlainString()));
        TableColumn<BankTransaction, String> after = new TableColumn<>("Balance After");
        after.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(row.getValue().getBalanceAfter().toPlainString()));
        table.getColumns().addAll(transactionId, date, type, amount, after);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        Button reload = button("Refresh History");
        Button back = button("Back to Dashboard");
        Button[] controls = {reload, back};
        Runnable load = () -> {
            Task<List<BankTransaction>> task = new Task<>() {
                @Override protected List<BankTransaction> call() throws Exception { return service.history(id); }
            };
            execute(task, rows -> {
                table.getItems().setAll(rows);
                status.setText("Loaded " + rows.size() + " transactions (newest first).");
            }, controls);
        };
        reload.setOnAction(event -> load.run());
        back.setOnAction(event -> { if (!busy) showDashboard(); });
        root.getChildren().addAll(table, new HBox(10, reload, back));
        show(root, 860, 520);
        load.run();
    }

    public static void main(String[] args) { launch(args); }
}

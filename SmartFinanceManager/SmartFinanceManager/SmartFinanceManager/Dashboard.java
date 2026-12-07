
import java.time.LocalDate;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
//import javafx.scene.paint.Color;

public class Dashboard extends BorderPane {
    private final FinanceManager manager;
    private final Label incomeValue = new Label();
    private final Label expenseValue = new Label();
    private final Label balanceValue = new Label();
    private final Label safeValue = new Label();
    private final Label scoreValue = new Label();
    private final TableView<Transaction> transactionTable = new TableView<>();
    private final VBox budgetList = new VBox(8);
    private final VBox savingsList = new VBox(8);
    private final PieChart expenseChart = new PieChart();

    public Dashboard(FinanceManager manager) {
        this.manager = manager;
        setPadding(new Insets(18));
        setStyle("-fx-background-color: #f4f7fb;");

        Label title = new Label("Smart Finance Manager");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #172554;");
        Label subtitle = new Label("A simple place to understand and manage your money");
        subtitle.setStyle("-fx-text-fill: #64748b;");

        VBox heading = new VBox(4, title, subtitle);
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(
                makeTab("Overview", createOverview()),
                makeTab("Transactions", createTransactions()),
                makeTab("Budgets", createBudgets()),
                makeTab("Savings Goals", createSavings()),
                makeTab("Reports", createReports())
        );

        VBox root = new VBox(16, heading, tabs);
        root.setPadding(new Insets(5));
        setCenter(root);
        refreshAll();
    }

    private Tab makeTab(String name, javafx.scene.Node content) {
        Tab tab = new Tab(name, content);
        tab.setClosable(false);
        return tab;
    }

    private VBox createOverview() {
        GridPane cards = new GridPane();
        cards.setHgap(12);
        cards.setVgap(12);
        cards.add(summaryCard("Total income", incomeValue, "#dcfce7"), 0, 0);
        cards.add(summaryCard("Total expenses", expenseValue, "#fee2e2"), 1, 0);
        cards.add(summaryCard("Current balance", balanceValue, "#dbeafe"), 0, 1);
        cards.add(summaryCard("Safe to spend", safeValue, "#fef3c7"), 1, 1);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        cards.getColumnConstraints().addAll(c1, c2);

        expenseChart.setTitle("Expense categories");
        expenseChart.setLegendVisible(true);
        expenseChart.setPrefHeight(300);

        VBox scoreCard = new VBox(8, new Label("Financial health score"), scoreValue,
                new Label("Educational indicator based on the share of income remaining."));
        scoreCard.setPadding(new Insets(15));
        scoreCard.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        scoreValue.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2563eb;");

        HBox lower = new HBox(12, expenseChart, scoreCard);
        HBox.setHgrow(expenseChart, Priority.ALWAYS);
        HBox.setHgrow(scoreCard, Priority.ALWAYS);
        scoreCard.setPrefWidth(300);

        VBox content = new VBox(15, cards, lower);
        content.setPadding(new Insets(16));
        return content;
    }

    private VBox summaryCard(String title, Label value, String color) {
        Label heading = new Label(title);
        heading.setStyle("-fx-text-fill: #475569; -fx-font-size: 13px;");
        value.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        VBox card = new VBox(8, heading, value);
        card.setPadding(new Insets(16));
        card.setMinHeight(95);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");
        return card;
    }

    private VBox createTransactions() {
        TextField description = new TextField();
        description.setPromptText("Description (e.g. Part-time salary)");
        TextField category = new TextField();
        category.setPromptText("Category (e.g. Salary, Food)");
        TextField amount = new TextField();
        amount.setPromptText("Amount in Tk");
        DatePicker date = new DatePicker(LocalDate.now());
        ComboBox<String> type = new ComboBox<>(
                FXCollections.observableArrayList("Income", "Expense"));
        type.setValue("Expense");

        Button addButton = new Button("Add transaction");
        addButton.setDefaultButton(true);
        addButton.setOnAction(event -> {
            try {
                double value = Double.parseDouble(amount.getText().trim());
                if (type.getValue().equals("Income")) {
                    manager.addIncome(description.getText(), category.getText(), value, date.getValue());
                    showInfo("Income added successfully.");
                } else {
                    String warning = manager.addExpense(description.getText(),
                            category.getText(), value, date.getValue());
                    showInfo(warning.isBlank() ? "Expense added successfully." : warning);
                }
                description.clear();
                category.clear();
                amount.clear();
                refreshAll();
            } catch (NumberFormatException ex) {
                showError("Enter a valid number for the amount.");
            } catch (FinanceException | NullPointerException ex) {
                showError(ex.getMessage() == null ? "Please complete all fields." : ex.getMessage());
            }
        });

        HBox form = new HBox(8, type, description, category, amount, date, addButton);
        form.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(description, Priority.ALWAYS);
        HBox.setHgrow(category, Priority.ALWAYS);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getType()));
        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDescription()));
        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));
        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount (Tk)");
        amountCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.format("%.2f", data.getValue().getAmount())));
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDate().toString()));
        transactionTable.getColumns().addAll(
    java.util.List.of(
        typeCol,
        descCol,
        categoryCol,
        amountCol,
        dateCol
    )
);
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Button deleteButton = new Button("Delete selected transaction");
        deleteButton.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; "
                + "-fx-font-weight: bold;");
        deleteButton.setOnAction(event -> {
            Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Please select a transaction from the table first.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirm deletion");
            confirmation.setHeaderText("Delete this transaction?");
            confirmation.setContentText(String.format("%s: %s — Tk %.2f (%s)",
                    selected.getType(), selected.getDescription(),
                    selected.getAmount(), selected.getDate()));
            confirmation.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        manager.deleteTransaction(selected.getId());
                        refreshAll();
                        showInfo("Transaction deleted successfully.");
                    } catch (FinanceException ex) {
                        showError(ex.getMessage());
                    }
                }
            });
        });

        HBox transactionActions = new HBox(deleteButton);
        transactionActions.setAlignment(Pos.CENTER_RIGHT);
        VBox content = new VBox(14, new Label("Add a new transaction"), form,
                new Label("Transaction history"), transactionTable, transactionActions);
        content.setPadding(new Insets(16));
        VBox.setVgrow(transactionTable, Priority.ALWAYS);
        return content;
    }

    private VBox createBudgets() {
        TextField category = new TextField();
        category.setPromptText("Category (e.g. Food)");
        TextField limit = new TextField();
        limit.setPromptText("Budget limit in Tk");
        Button save = new Button("Save budget");
        save.setOnAction(event -> {
            try {
                manager.setBudget(category.getText(), Double.parseDouble(limit.getText().trim()));
                category.clear();
                limit.clear();
                refreshAll();
                showInfo("Budget saved.");
            } catch (NumberFormatException ex) {
                showError("Enter a valid budget amount.");
            } catch (FinanceException ex) {
                showError(ex.getMessage());
            }
        });

        HBox form = new HBox(8, category, limit, save);
        HBox.setHgrow(category, Priority.ALWAYS);
        HBox.setHgrow(limit, Priority.ALWAYS);
        VBox content = new VBox(14, new Label("Set a spending limit for a category"),
                form, new Label("Your budgets"), budgetList);
        content.setPadding(new Insets(16));
        return content;
    }

    private VBox createSavings() {
        TextField name = new TextField();
        name.setPromptText("Goal name (e.g. New laptop)");
        TextField target = new TextField();
        target.setPromptText("Target amount in Tk");
        Button add = new Button("Create goal");
        add.setOnAction(event -> {
            try {
                manager.addSavingsGoal(name.getText(), Double.parseDouble(target.getText().trim()));
                name.clear();
                target.clear();
                refreshAll();
                showInfo("Savings goal created.");
            } catch (NumberFormatException ex) {
                showError("Enter a valid target amount.");
            } catch (FinanceException ex) {
                showError(ex.getMessage());
            }
        });

        HBox form = new HBox(8, name, target, add);
        HBox.setHgrow(name, Priority.ALWAYS);
        HBox.setHgrow(target, Priority.ALWAYS);
        VBox content = new VBox(14, new Label("Create a savings goal"), form,
                new Label("Your savings goals"), savingsList);
        content.setPadding(new Insets(16));
        return content;
    }

    private VBox createReports() {
        TextArea reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setPromptText("Click Generate report to view your financial summary.");
        Button generate = new Button("Generate and save report");
        generate.setOnAction(event -> {
            try {
                reportArea.setText(manager.createAndSaveReport());
                showInfo("Report saved in data/financial-report.txt");
            } catch (FinanceException ex) {
                showError(ex.getMessage());
            }
        });
        VBox content = new VBox(12, new Label("Your financial report"), generate, reportArea);
        content.setPadding(new Insets(16));
        VBox.setVgrow(reportArea, Priority.ALWAYS);
        return content;
    }

    private void refreshAll() {
        incomeValue.setText(money(manager.getTotalIncome()));
        expenseValue.setText(money(manager.getTotalExpenses()));
        balanceValue.setText(money(manager.getBalance()));
        safeValue.setText(money(manager.getSafeToSpend()));
        scoreValue.setText(manager.getFinancialHealthScore() + " / 100");

        transactionTable.setItems(FXCollections.observableArrayList(manager.getTransactions()));

        expenseChart.setData(FXCollections.observableArrayList());
        Map<String, Double> categoryTotals = new java.util.LinkedHashMap<>();
        for (Transaction transaction : manager.getTransactions()) {
            if (transaction instanceof Expense) {
                categoryTotals.merge(transaction.getCategory(), transaction.getAmount(), Double::sum);
            }
        }
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            expenseChart.getData().add(new PieChart.Data(
                    entry.getKey() + " (Tk " + String.format("%.0f", entry.getValue()) + ")",
                    entry.getValue()));
        }

        budgetList.getChildren().clear();
        if (manager.getBudgets().isEmpty()) {
            budgetList.getChildren().add(new Label("No budgets yet."));
        }
        for (Map.Entry<String, Double> entry : manager.getBudgets().entrySet()) {
            double spent = 0;
            for (Transaction t : manager.getTransactions()) {
                if (t instanceof Expense && t.getCategory().equalsIgnoreCase(entry.getKey())) {
                    spent += t.getAmount();
                }
            }
            Label item = new Label(String.format("%s — spent Tk %.2f of Tk %.2f",
                    entry.getKey(), spent, entry.getValue()));
            budgetList.getChildren().add(item);
        }

        savingsList.getChildren().clear();
        if (manager.getSavingsGoals().isEmpty()) {
            savingsList.getChildren().add(new Label("No savings goals yet."));
        }
        for (int i = 0; i < manager.getSavingsGoals().size(); i++) {
            SavingsGoal goal = manager.getSavingsGoals().get(i);
            ProgressBar progress = new ProgressBar(goal.getProgressPercent() / 100.0);
            progress.setMaxWidth(Double.MAX_VALUE);
            Label info = new Label(String.format("%s — Tk %.2f / Tk %.2f (%.0f%%)%s",
                    goal.getName(), goal.getSaved(), goal.getTarget(),
                    goal.getProgressPercent(), goal.isCompleted() ? " — Completed!" : ""));
            TextField contribution = new TextField();
            contribution.setPromptText("Contribution Tk");
            Button contribute = new Button("Add");
            final int goalIndex = i;
            contribute.setOnAction(event -> {
                try {
                    manager.addSavingsContribution(goalIndex,
                            Double.parseDouble(contribution.getText().trim()));
                    refreshAll();
                    showInfo("Contribution added.");
                } catch (NumberFormatException ex) {
                    showError("Enter a valid contribution amount.");
                } catch (FinanceException ex) {
                    showError(ex.getMessage());
                }
            });
            HBox actions = new HBox(8, contribution, contribute);
            VBox goalBox = new VBox(6, info, progress, actions);
            goalBox.setPadding(new Insets(10));
            goalBox.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
            savingsList.getChildren().add(goalBox);
        }
    }

    private String money(double amount) {
        return String.format("Tk %.2f", amount);
    }

    private void showInfo(String message) {
        if (message == null || message.isBlank()) message = "Done.";
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Smart Finance Manager");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Please check your input");
        alert.setHeaderText("Something needs your attention.");
        alert.setContentText(message);
        alert.showAndWait();
    }
}

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FinanceManager {
    private final IncomeManager incomeManager = new IncomeManager();
    private final ExpenseManager expenseManager = new ExpenseManager();
    private final BudgetManager budgetManager = new BudgetManager();
    private final SavingsGoalManager savingsManager = new SavingsGoalManager();
    private final FileManager fileManager;
    private final ReportGenerator reportGenerator = new ReportGenerator();

    public FinanceManager() throws FinanceException {
        fileManager = new FileManager();
        loadData();
    }

    private void loadData() throws FinanceException {
        List<Income> incomes = new ArrayList<>();
        List<Expense> expenses = new ArrayList<>();

        for (Transaction transaction : fileManager.loadTransactions()) {
            if (transaction instanceof Income income) {
                incomes.add(income);
            } else if (transaction instanceof Expense expense) {
                expenses.add(expense);
            }
        }
        incomeManager.load(incomes);
        expenseManager.load(expenses);
        budgetManager.load(fileManager.loadBudgets());
        savingsManager.load(fileManager.loadSavingsGoals());
    }

    public void addIncome(String description, String category,
                          double amount, LocalDate date) throws FinanceException {
        validateTransaction(description, category, amount);
        incomeManager.add(new Income(UUID.randomUUID().toString(),
                description.trim(), category.trim(), amount, date));
        saveData();
    }

    public String addExpense(String description, String category,
                             double amount, LocalDate date) throws FinanceException {
        validateTransaction(description, category, amount);
        expenseManager.add(new Expense(UUID.randomUUID().toString(),
                description.trim(), category.trim(), amount, date));
        saveData();
        return budgetManager.checkWarning(category.trim(),
                expenseManager.getTotalForCategory(category.trim()));
    }

    private void validateTransaction(String description, String category,
                                     double amount) throws FinanceException {
        if (description == null || description.isBlank()) {
            throw new FinanceException("Please enter a description.");
        }
        if (category == null || category.isBlank()) {
            throw new FinanceException("Please enter a category.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new FinanceException("Amount must be greater than zero.");
        }
        if (description.contains("|") || category.contains("|")) {
            throw new FinanceException("Please do not use the | character.");
        }
    }

    public void setBudget(String category, double amount) throws FinanceException {
        budgetManager.setBudget(category, amount);
        saveData();
    }

    public void addSavingsGoal(String name, double target) throws FinanceException {
        savingsManager.addGoal(name, target);
        saveData();
    }

    public void addSavingsContribution(int index, double amount) throws FinanceException {
        savingsManager.addContribution(index, amount);
        saveData();
    }

    public void deleteTransaction(String transactionId) throws FinanceException {
        if (transactionId == null || transactionId.isBlank()) {
            throw new FinanceException("Please select a transaction to delete.");
        }

        boolean removed = incomeManager.removeById(transactionId);
        removed = expenseManager.removeById(transactionId) || removed;
        if (!removed) {
            throw new FinanceException("The selected transaction could not be found.");
        }
        saveData();
    }

    public List<Transaction> getTransactions() {
        List<Transaction> all = new ArrayList<>();
        all.addAll(incomeManager.getAll());
        all.addAll(expenseManager.getAll());
        all.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        return all;
    }

    public List<SavingsGoal> getSavingsGoals() {
        return savingsManager.getAll();
    }

    public Map<String, Double> getBudgets() {
        return budgetManager.getAll();
    }

    public double getTotalIncome() { return incomeManager.getTotal(); }
    public double getTotalExpenses() { return expenseManager.getTotal(); }
    public double getBalance() { return getTotalIncome() - getTotalExpenses(); }

    // Safe-to-spend = current balance minus money still reserved in budgets.
    public double getSafeToSpend() {
        double remainingBudgets = 0;
        for (Map.Entry<String, Double> entry : budgetManager.getAll().entrySet()) {
            double spent = expenseManager.getTotalForCategory(entry.getKey());
            remainingBudgets += Math.max(0, entry.getValue() - spent);
        }
        return Math.max(0, getBalance() - remainingBudgets);
    }

    // Simple educational score based on the percentage of income not spent.
    public int getFinancialHealthScore() {
        if (getTotalIncome() <= 0) return 0;
        double savingsRate = (getTotalIncome() - getTotalExpenses())
                / getTotalIncome() * 100;
        return (int) Math.max(0, Math.min(100, savingsRate));
    }

    public String createAndSaveReport() throws FinanceException {
        String report = reportGenerator.createReport(getTransactions(),
                getBudgets(), getSavingsGoals(), getTotalIncome(), getTotalExpenses());
        fileManager.saveReport(report);
        return report;
    }

    private void saveData() throws FinanceException {
        List<Transaction> all = getTransactions();
        fileManager.saveAll(all, budgetManager.getAll(), savingsManager.getAll());
    }
}

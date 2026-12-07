import java.util.LinkedHashMap;
import java.util.Map;

public class BudgetManager {
    private final Map<String, Double> budgets = new LinkedHashMap<>();

    public void setBudget(String category, double limit) throws FinanceException {
        if (category == null || category.isBlank()) {
            throw new FinanceException("Please enter a budget category.");
        }
        if (!Double.isFinite(limit) || limit <= 0) {
            throw new FinanceException("Budget must be greater than zero.");
        }
        budgets.put(category.trim(), limit);
    }

    public Map<String, Double> getAll() {
        return new LinkedHashMap<>(budgets);
    }

    public double getTotalAllocated() {
        double total = 0;
        for (double amount : budgets.values()) {
            total += amount;
        }
        return total;
    }

    public String checkWarning(String category, double spent) {
        for (String savedCategory : budgets.keySet()) {
            if (savedCategory.equalsIgnoreCase(category)) {
                double limit = budgets.get(savedCategory);
                if (spent > limit) {
                    return "Warning: " + category + " spending is over its budget!";
                }
                if (spent >= limit * 0.8) {
                    return "Heads up: you have used at least 80% of your "
                            + category + " budget.";
                }
            }
        }
        return "";
    }

    public void load(Map<String, Double> savedBudgets) {
        budgets.clear();
        budgets.putAll(savedBudgets);
    }
}

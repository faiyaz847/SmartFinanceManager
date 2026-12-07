import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {
    private final List<Expense> expenses = new ArrayList<>();

    public void add(Expense expense) {
        expenses.add(expense);
    }

    public boolean removeById(String id) {
        return expenses.removeIf(expense -> expense.getId().equals(id));
    }

    public List<Expense> getAll() {
        return new ArrayList<>(expenses);
    }

    public double getTotal() {
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }

    public double getTotalForCategory(String category) {
        double total = 0;
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(category)) {
                total += expense.getAmount();
            }
        }
        return total;
    }

    public void load(List<Expense> savedExpenses) {
        expenses.clear();
        expenses.addAll(savedExpenses);
    }
}

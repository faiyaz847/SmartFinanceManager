import java.util.ArrayList;
import java.util.List;

public class SavingsGoalManager {
    private final List<SavingsGoal> goals = new ArrayList<>();

    public void addGoal(String name, double target) throws FinanceException {
        if (name == null || name.isBlank()) {
            throw new FinanceException("Please enter a goal name.");
        }
        if (!Double.isFinite(target) || target <= 0) {
            throw new FinanceException("Target must be greater than zero.");
        }
        goals.add(new SavingsGoal(name.trim(), target, 0));
    }

    public void addContribution(int index, double amount) throws FinanceException {
        if (index < 0 || index >= goals.size()) {
            throw new FinanceException("Please select a valid savings goal.");
        }
        goals.get(index).addContribution(amount);
    }

    public List<SavingsGoal> getAll() {
        return new ArrayList<>(goals);
    }

    public void load(List<SavingsGoal> savedGoals) {
        goals.clear();
        goals.addAll(savedGoals);
    }
}

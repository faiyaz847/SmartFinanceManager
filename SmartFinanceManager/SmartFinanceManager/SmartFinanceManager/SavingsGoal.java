// A simple data class describing one savings target.
public class SavingsGoal {
    private final String name;
    private final double target;
    private double saved;

    public SavingsGoal(String name, double target, double saved) {
        this.name = name;
        this.target = target;
        this.saved = saved;
    }

    public String getName() { return name; }
    public double getTarget() { return target; }
    public double getSaved() { return saved; }

    public void addContribution(double amount) throws FinanceException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new FinanceException("Contribution must be greater than zero.");
        }
        saved += amount;
    }

    public double getProgressPercent() {
        return Math.min(100, (saved / target) * 100);
    }

    public boolean isCompleted() {
        return saved >= target;
    }
}

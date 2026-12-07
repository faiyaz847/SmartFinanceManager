import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportGenerator {
    public String createReport(List<Transaction> transactions,
                               Map<String, Double> budgets,
                               List<SavingsGoal> goals,
                               double income, double expenses) {
        StringBuilder report = new StringBuilder();
        report.append("SMART FINANCE MANAGER - FINANCIAL REPORT\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("----------------------------------------\n");
        report.append(String.format("Total income:    Tk %.2f%n", income));
        report.append(String.format("Total expenses:  Tk %.2f%n", expenses));
        report.append(String.format("Current balance: Tk %.2f%n", income - expenses));
        report.append("\nTRANSACTIONS\n");
        for (Transaction t : transactions) {
            report.append(String.format("%s | %s | %s | Tk %.2f | %s%n",
                    t.getType(), t.getDescription(), t.getCategory(),
                    t.getAmount(), t.getDate()));
        }

        report.append("\nBUDGETS\n");
        for (Map.Entry<String, Double> entry : budgets.entrySet()) {
            report.append(entry.getKey()).append(": Tk ")
                    .append(String.format("%.2f", entry.getValue())).append("\n");
        }

        report.append("\nSAVINGS GOALS\n");
        for (SavingsGoal goal : goals) {
            report.append(String.format("%s: Tk %.2f / Tk %.2f (%.0f%%)%n",
                    goal.getName(), goal.getSaved(), goal.getTarget(),
                    goal.getProgressPercent()));
        }
        return report.toString();
    }
}

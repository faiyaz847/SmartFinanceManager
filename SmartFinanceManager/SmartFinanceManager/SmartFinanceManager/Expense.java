import java.time.LocalDate;

public class Expense extends Transaction {
    public Expense(String id, String description, String category,
                   double amount, LocalDate date) {
        super(id, description, category, amount, date);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }
}

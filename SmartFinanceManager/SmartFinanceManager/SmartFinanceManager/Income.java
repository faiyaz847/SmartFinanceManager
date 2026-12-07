import java.time.LocalDate;

public class Income extends Transaction {
    public Income(String id, String description, String category,
                  double amount, LocalDate date) {
        super(id, description, category, amount, date);
    }

    @Override
    public String getType() {
        return "INCOME";
    }
}

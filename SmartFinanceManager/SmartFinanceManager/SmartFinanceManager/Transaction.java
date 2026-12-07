import java.time.LocalDate;

// Abstract parent class: Income and Expense share these common details.
public abstract class Transaction {
    private final String id;
    private final String description;
    private final String category;
    private final double amount;
    private final LocalDate date;

    public Transaction(String id, String description, String category,
                       double amount, LocalDate date) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }

    public abstract String getType();
}

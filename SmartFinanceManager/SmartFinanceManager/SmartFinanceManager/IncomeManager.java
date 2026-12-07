import java.util.ArrayList;
import java.util.List;

public class IncomeManager {
    private final List<Income> incomes = new ArrayList<>();

    public void add(Income income) {
        incomes.add(income);
    }

    public boolean removeById(String id) {
        return incomes.removeIf(income -> income.getId().equals(id));
    }

    public List<Income> getAll() {
        return new ArrayList<>(incomes);
    }

    public double getTotal() {
        double total = 0;
        for (Income income : incomes) {
            total += income.getAmount();
        }
        return total;
    }

    public void load(List<Income> savedIncomes) {
        incomes.clear();
        incomes.addAll(savedIncomes);
    }
}

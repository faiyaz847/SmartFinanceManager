import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FileManager {
    private final Path dataFolder = Path.of("data");
    private final Path transactionsFile = dataFolder.resolve("transactions.txt");
    private final Path budgetsFile = dataFolder.resolve("budgets.txt");
    private final Path savingsFile = dataFolder.resolve("savings.txt");

    public FileManager() throws FinanceException {
        try {
            Files.createDirectories(dataFolder);
            createIfMissing(transactionsFile);
            createIfMissing(budgetsFile);
            createIfMissing(savingsFile);
        } catch (IOException ex) {
            throw new FinanceException("Could not create the data files.", ex);
        }
    }

    private void createIfMissing(Path path) throws IOException {
        if (Files.notExists(path)) {
            Files.createFile(path);
        }
    }

    public List<Transaction> loadTransactions() throws FinanceException {
        List<Transaction> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(transactionsFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length != 6) continue;
                    String type = p[0];
                    String id = p[1];
                    String description = p[2];
                    String category = p[3];
                    double amount = Double.parseDouble(p[4]);
                    LocalDate date = LocalDate.parse(p[5]);

                    if (type.equals("INCOME")) {
                        result.add(new Income(id, description, category, amount, date));
                    } else if (type.equals("EXPENSE")) {
                        result.add(new Expense(id, description, category, amount, date));
                    }
                } catch (RuntimeException ignored) {
                    // Ignore a damaged row and continue loading the other rows.
                }
            }
            return result;
        } catch (IOException ex) {
            throw new FinanceException("Could not read transactions.txt.", ex);
        }
    }

    public Map<String, Double> loadBudgets() throws FinanceException {
        Map<String, Double> result = new LinkedHashMap<>();
        try {
            for (String line : Files.readAllLines(budgetsFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length == 2) result.put(p[0], Double.parseDouble(p[1]));
                } catch (RuntimeException ignored) {
                    // Skip invalid rows.
                }
            }
            return result;
        } catch (IOException ex) {
            throw new FinanceException("Could not read budgets.txt.", ex);
        }
    }

    public List<SavingsGoal> loadSavingsGoals() throws FinanceException {
        List<SavingsGoal> result = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(savingsFile, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length == 3) {
                        result.add(new SavingsGoal(p[0],
                                Double.parseDouble(p[1]), Double.parseDouble(p[2])));
                    }
                } catch (RuntimeException ignored) {
                    // Skip invalid rows.
                }
            }
            return result;
        } catch (IOException ex) {
            throw new FinanceException("Could not read savings.txt.", ex);
        }
    }

    public void saveAll(List<Transaction> transactions,
                        Map<String, Double> budgets,
                        List<SavingsGoal> goals) throws FinanceException {
        try {
            List<String> transactionLines = new ArrayList<>();
            for (Transaction t : transactions) {
                transactionLines.add(t.getType() + "|" + clean(t.getId()) + "|"
                        + clean(t.getDescription()) + "|" + clean(t.getCategory()) + "|"
                        + t.getAmount() + "|" + t.getDate());
            }
            Files.write(transactionsFile, transactionLines, StandardCharsets.UTF_8);

            List<String> budgetLines = new ArrayList<>();
            for (Map.Entry<String, Double> entry : budgets.entrySet()) {
                budgetLines.add(clean(entry.getKey()) + "|" + entry.getValue());
            }
            Files.write(budgetsFile, budgetLines, StandardCharsets.UTF_8);

            List<String> savingsLines = new ArrayList<>();
            for (SavingsGoal goal : goals) {
                savingsLines.add(clean(goal.getName()) + "|" + goal.getTarget()
                        + "|" + goal.getSaved());
            }
            Files.write(savingsFile, savingsLines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new FinanceException("Could not save your finance data.", ex);
        }
    }

    public void saveReport(String report) throws FinanceException {
        try {
            Files.writeString(dataFolder.resolve("financial-report.txt"),
                    report, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new FinanceException("Could not save the report.", ex);
        }
    }

    private String clean(String value) {
        return value.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }
}

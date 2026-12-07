// Our own checked exception for finance and file-related errors.
public class FinanceException extends Exception {
    public FinanceException(String message) {
        super(message);
    }

    public FinanceException(String message, Throwable cause) {
        super(message, cause);
    }
}

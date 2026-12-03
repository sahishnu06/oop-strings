package careerapp.db;

/**
 * Thrown by the data layer when a database operation fails.
 *
 * <p>It wraps the checked {@link java.sql.SQLException} so the GUI and service
 * code don't need {@code throws SQLException} everywhere. Catch it in the
 * controller and show the message in an alert.</p>
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

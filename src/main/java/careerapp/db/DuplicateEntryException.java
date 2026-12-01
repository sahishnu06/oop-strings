package careerapp.db;

/**
 * Thrown when an insert or update breaks a UNIQUE rule, for example
 * registering with an email that already exists or adding a career title
 * that is already taken. The GUI can catch this specifically and show
 * a friendly message instead of a generic database error.
 */
public class DuplicateEntryException extends DataAccessException {

    private static final long serialVersionUID = 1L;

    public DuplicateEntryException(String message, Throwable cause) {
        super(message, cause);
    }
}

package careerapp.model;

/** The two kinds of account. Stored in the users.role column by name. */
public enum Role {
    STUDENT("Student"),
    ADVISER("Career Adviser");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

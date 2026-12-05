package com.careerapp.model;

/** The two roles a user account can have. */
public enum Role {
    STUDENT("Student"),
    CAREER_ADVISER("Career Adviser");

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

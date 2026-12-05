package com.careerapp.model;

/** The five-point rating scale used for both student skills and career requirements. */
public enum ProficiencyLevel {
    NONE(0, "None"),
    NOVICE(1, "1 - Novice"),
    BEGINNER(2, "2 - Beginner"),
    INTERMEDIATE(3, "3 - Intermediate"),
    ADVANCED(4, "4 - Advanced"),
    EXPERT(5, "5 - Expert");

    private final int value;
    private final String label;

    ProficiencyLevel(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    /** Converts a stored integer back to a level. */
    public static ProficiencyLevel fromValue(int value) {
        for (ProficiencyLevel level : values()) {
            if (level.value == value) {
                return level;
            }
        }
        throw new IllegalArgumentException("Proficiency must be between 0 and 5, got " + value);
    }

    /** @return the levels a user can pick (excludes NONE) */
    public static ProficiencyLevel[] ratable() {
        return new ProficiencyLevel[]{NOVICE, BEGINNER, INTERMEDIATE, ADVANCED, EXPERT};
    }

    @Override
    public String toString() {
        return label;
    }
}

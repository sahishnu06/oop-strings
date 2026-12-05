package com.careerapp.model;

/** An academic or professional qualification held by a student. */
public class Qualification extends Entity {
    private String title;
    private String institution;
    private String level;
    private int yearAwarded;

    public Qualification(String title, String institution, String level, int yearAwarded) {
        this.title = title;
        this.institution = institution;
        this.level = level;
        this.yearAwarded = yearAwarded;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getYearAwarded() {
        return yearAwarded;
    }

    public void setYearAwarded(int yearAwarded) {
        this.yearAwarded = yearAwarded;
    }

    @Override
    public String toString() {
        return title + " (" + level + ", " + yearAwarded + ")";
    }
}

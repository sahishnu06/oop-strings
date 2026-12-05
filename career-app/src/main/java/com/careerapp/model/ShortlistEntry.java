package com.careerapp.model;

import java.time.LocalDateTime;

/** A career that a student has saved to their personal shortlist. */
public class ShortlistEntry {
    private final Career career;
    private final LocalDateTime addedAt;

    public ShortlistEntry(Career career, LocalDateTime addedAt) {
        this.career = career;
        this.addedAt = addedAt;
    }

    public Career getCareer() {
        return career;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }
}

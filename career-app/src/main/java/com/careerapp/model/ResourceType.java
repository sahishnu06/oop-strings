package com.careerapp.model;

/** Kinds of learning or development resource. */
public enum ResourceType {
    ONLINE_COURSE("Online course"),
    BOOK("Book"),
    VIDEO("Video"),
    WORKSHOP("Workshop"),
    ARTICLE("Article"),
    CERTIFICATION("Certification");

    private final String label;

    ResourceType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}

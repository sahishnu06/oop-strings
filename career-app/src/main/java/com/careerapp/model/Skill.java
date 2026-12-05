package com.careerapp.model;

/** A skill such as "Java Programming", grouped into a category such as "Technical". */
public class Skill extends NamedEntity {
    private String category;

    public Skill(int id, String name, String category) {
        super(id, name);
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

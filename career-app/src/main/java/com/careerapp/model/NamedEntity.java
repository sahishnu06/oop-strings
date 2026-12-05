package com.careerapp.model;

/** An entity that is identified to users by a simple name (skills, sectors, interests). */
public abstract class NamedEntity extends Entity implements Comparable<NamedEntity> {
    private String name;

    protected NamedEntity(int id, String name) {
        setId(id);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int compareTo(NamedEntity other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return name;
    }
}

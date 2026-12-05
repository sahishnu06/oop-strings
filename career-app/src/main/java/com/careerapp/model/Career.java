package com.careerapp.model;

import java.util.ArrayList;
import java.util.List;

/** A career profile defined by an adviser: description, sector, salary and skill requirements. */
public class Career extends Entity {
    private String title;
    private Sector sector;
    private String description;
    private int averageSalary;
    private final List<SkillRequirement> requirements = new ArrayList<>();
    private final List<Interest> relatedInterests = new ArrayList<>();

    public Career(String title, Sector sector, String description, int averageSalary) {
        this.title = title;
        this.sector = sector;
        this.description = description;
        this.averageSalary = averageSalary;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getAverageSalary() {
        return averageSalary;
    }

    public void setAverageSalary(int averageSalary) {
        this.averageSalary = averageSalary;
    }

    public List<SkillRequirement> getRequirements() {
        return requirements;
    }

    public List<Interest> getRelatedInterests() {
        return relatedInterests;
    }

    public void setRequirements(List<SkillRequirement> list) {
        requirements.clear();
        requirements.addAll(list);
    }

    public void setRelatedInterests(List<Interest> list) {
        relatedInterests.clear();
        relatedInterests.addAll(list);
    }

    /** @return the sum of all requirement weights (used to normalise scores) */
    public int getTotalWeight() {
        return requirements.stream().mapToInt(SkillRequirement::getWeight).sum();
    }

    @Override
    public String toString() {
        return title;
    }
}

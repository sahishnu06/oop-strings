package com.careerapp.model;

import java.util.Objects;

/** A skill a career needs, the minimum proficiency expected, and how important it is (weight 1-5). */
public class SkillRequirement {
    public static final int MIN_WEIGHT = 1;
    public static final int MAX_WEIGHT = 5;

    private final Skill skill;
    private ProficiencyLevel requiredLevel;
    private int weight;

    public SkillRequirement(Skill skill, ProficiencyLevel requiredLevel, int weight) {
        this.skill = Objects.requireNonNull(skill, "skill");
        setRequiredLevel(requiredLevel);
        setWeight(weight);
    }

    public Skill getSkill() {
        return skill;
    }

    public ProficiencyLevel getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(ProficiencyLevel requiredLevel) {
        if (requiredLevel == null || requiredLevel == ProficiencyLevel.NONE) {
            throw new IllegalArgumentException("A required level must be between 1 and 5");
        }
        this.requiredLevel = requiredLevel;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        if (weight < MIN_WEIGHT || weight > MAX_WEIGHT) {
            throw new IllegalArgumentException("Weight must be between 1 and 5");
        }
        this.weight = weight;
    }
}

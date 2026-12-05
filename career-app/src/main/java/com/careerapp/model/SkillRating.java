package com.careerapp.model;

import java.util.Objects;

/** A student's self-assessed proficiency in one skill. */
public class SkillRating {
    private final Skill skill;
    private ProficiencyLevel level;

    public SkillRating(Skill skill, ProficiencyLevel level) {
        this.skill = Objects.requireNonNull(skill, "skill");
        this.level = Objects.requireNonNull(level, "level");
    }

    public Skill getSkill() {
        return skill;
    }

    public ProficiencyLevel getLevel() {
        return level;
    }

    public void setLevel(ProficiencyLevel level) {
        this.level = Objects.requireNonNull(level, "level");
    }
}

package com.careerapp.model;

/**
 * The outcome of comparing a student's level in one skill with a career's requirement.
 * A comparison is either a matched skill ({@link #isMet()}) or a skill gap.
 */
public class SkillComparison {
    private final Skill skill;
    private final ProficiencyLevel studentLevel;
    private final ProficiencyLevel requiredLevel;

    public SkillComparison(Skill skill, ProficiencyLevel studentLevel, ProficiencyLevel requiredLevel) {
        this.skill = skill;
        this.studentLevel = studentLevel;
        this.requiredLevel = requiredLevel;
    }

    public Skill getSkill() {
        return skill;
    }

    public ProficiencyLevel getStudentLevel() {
        return studentLevel;
    }

    public ProficiencyLevel getRequiredLevel() {
        return requiredLevel;
    }

    public boolean isMet() {
        return studentLevel.getValue() >= requiredLevel.getValue();
    }

    /** @return how many levels the student is short by (0 when met) */
    public int getShortfall() {
        return Math.max(0, requiredLevel.getValue() - studentLevel.getValue());
    }

    @Override
    public String toString() {
        return skill.getName() + " (you " + studentLevel.getValue() + " / needs " + requiredLevel.getValue() + ")";
    }
}

package careerapp.model;

/**
 * How a student's level in one skill compares with what a career needs.
 * Whether it is a match or a gap is calculated, never stored.
 */
public class SkillComparison {

    private final Skill skill;
    private final int studentLevel;    // 0 means the student hasn't rated this skill
    private final int requiredLevel;

    public SkillComparison(Skill skill, int studentLevel, int requiredLevel) {
        this.skill = skill;
        this.studentLevel = studentLevel;
        this.requiredLevel = requiredLevel;
    }

    public Skill getSkill() { return skill; }
    public int getStudentLevel() { return studentLevel; }
    public int getRequiredLevel() { return requiredLevel; }

    /** True if the student is below the level the career requires. */
    public boolean isGap() {
        return studentLevel < requiredLevel;
    }

    /** How many levels short the student is (0 if matched). */
    public int getGapSize() {
        return Math.max(0, requiredLevel - studentLevel);
    }

    @Override
    public String toString() {
        return skill + ": " + studentLevel + "/" + requiredLevel + (isGap() ? " (gap)" : " (matched)");
    }
}

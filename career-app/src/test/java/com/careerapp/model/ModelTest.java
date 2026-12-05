package com.careerapp.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private final Skill java = new Skill(1, "Java", "Technical");
    private final Skill sql = new Skill(2, "SQL", "Technical");

    @Test
    void permissionsDifferByRole() {
        User student = new Student("Alex", "alex@example.com");
        User adviser = new CareerAdviser("Dana", "dana@example.com");
        assertTrue(student.hasPermission(Permission.GENERATE_RECOMMENDATIONS));
        assertFalse(student.hasPermission(Permission.MANAGE_CAREERS));
        assertTrue(adviser.hasPermission(Permission.MANAGE_CAREERS));
        assertFalse(adviser.hasPermission(Permission.MANAGE_SHORTLIST));
        assertEquals(Role.STUDENT, student.getRole());
        assertEquals(Role.CAREER_ADVISER, adviser.getRole());
    }

    @Test
    void rateSkillAddsThenUpdates() {
        Student s = new Student("Alex", "alex@example.com");
        assertFalse(s.hasSkills());
        assertEquals(ProficiencyLevel.NONE, s.getProficiency(java));
        s.rateSkill(java, ProficiencyLevel.BEGINNER);
        s.rateSkill(java, ProficiencyLevel.ADVANCED);
        assertEquals(1, s.getSkills().size());
        assertEquals(ProficiencyLevel.ADVANCED, s.getProficiency(java));
        s.removeSkill(java);
        assertTrue(s.getSkills().isEmpty());
    }

    @Test
    void requirementRejectsInvalidWeightOrLevel() {
        assertThrows(IllegalArgumentException.class, () -> new SkillRequirement(java, ProficiencyLevel.NONE, 3));
        assertThrows(IllegalArgumentException.class, () -> new SkillRequirement(java, ProficiencyLevel.EXPERT, 6));
        Career c = new Career("Dev", new Sector(1, "Tech"), "d", 1);
        c.getRequirements().add(new SkillRequirement(java, ProficiencyLevel.EXPERT, 4));
        c.getRequirements().add(new SkillRequirement(sql, ProficiencyLevel.NOVICE, 2));
        assertEquals(6, c.getTotalWeight());
    }

    @Test
    void proficiencyLevelRoundTrips() {
        for (ProficiencyLevel l : ProficiencyLevel.values()) {
            assertSame(l, ProficiencyLevel.fromValue(l.getValue()));
        }
        assertThrows(IllegalArgumentException.class, () -> ProficiencyLevel.fromValue(6));
        assertEquals(5, ProficiencyLevel.ratable().length);
    }

    @Test
    void resultSplitsMatchesAndGaps() {
        Career c = new Career("Dev", new Sector(1, "Tech"), "d", 1);
        RecommendationResult r = new RecommendationResult(c, 62.5, List.of(
                new SkillComparison(java, ProficiencyLevel.ADVANCED, ProficiencyLevel.INTERMEDIATE),
                new SkillComparison(sql, ProficiencyLevel.NOVICE, ProficiencyLevel.ADVANCED)));
        assertEquals(1, r.getMatchedSkills().size());
        assertEquals(1, r.getSkillGaps().size());
        assertEquals(3, r.getSkillGaps().get(0).getShortfall());
        assertEquals("Good match", r.getMatchBand());
    }

    @Test
    void entityEqualityUsesIdOnceSaved() {
        assertEquals(new Skill(3, "A", "x"), new Skill(3, "B", "y"));
        assertNotEquals(new Skill(0, "A", "x"), new Skill(0, "A", "x"));
        assertThrows(IllegalArgumentException.class, () -> new Skill(-1, "A", "x"));
    }
}

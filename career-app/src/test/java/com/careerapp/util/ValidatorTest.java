package com.careerapp.util;

import com.careerapp.exception.ValidationException;
import com.careerapp.model.Career;
import com.careerapp.model.LearningResource;
import com.careerapp.model.ProficiencyLevel;
import com.careerapp.model.Qualification;
import com.careerapp.model.ResourceType;
import com.careerapp.model.Sector;
import com.careerapp.model.Skill;
import com.careerapp.model.SkillRequirement;
import com.careerapp.model.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "plainaddress", "a@b", "a b@example.com", "@example.com"})
    void rejectsInvalidEmails(String email) {
        assertThrows(ValidationException.class, () -> Validator.validateEmail(email));
    }

    @Test
    void normalisesValidEmail() throws Exception {
        assertEquals("first.last@aru.ac.uk", Validator.validateEmail("  First.Last@ARU.ac.uk "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"short1", "longenough", "12345678", "has space1"})
    void rejectsWeakPasswords(String pw) {
        assertThrows(ValidationException.class, () -> Validator.validatePassword(pw));
    }

    @Test
    void acceptsNamesWithApostrophesAndAccents() throws Exception {
        assertEquals("Gonçalo O'Neil-Costa", Validator.validateName(" Gonçalo O'Neil-Costa "));
        assertThrows(ValidationException.class, () -> Validator.validateName("R2-D2"));
    }

    @Test
    void parseIntReportsFriendlyErrors() throws Exception {
        assertEquals(32000, Validator.parseInt("32,000", "Salary", 0, 1_000_000));
        ValidationException e = assertThrows(ValidationException.class,
                () -> Validator.parseInt("abc", "Salary", 0, 10));
        assertEquals("Salary must be a whole number.", e.getMessage());
        assertThrows(ValidationException.class, () -> Validator.parseInt("11", "Salary", 0, 10));
    }

    @Test
    void urlsAreOptionalButMustBeWebAddresses() throws Exception {
        assertEquals("", Validator.validateOptionalUrl("  "));
        assertEquals("https://example.com/course", Validator.validateOptionalUrl("https://example.com/course"));
        assertThrows(ValidationException.class, () -> Validator.validateOptionalUrl("ftp://example.com"));
        assertThrows(ValidationException.class, () -> Validator.validateOptionalUrl("example.com"));
    }

    @Test
    void studentProfileNeedsCourseAndValidYear() {
        Student s = new Student("Alex", "alex@example.com");
        assertThrows(ValidationException.class, () -> Validator.validateStudentProfile(s));
        s.setCourse("BSc Computer Science");
        s.setYearOfStudy(9);
        assertThrows(ValidationException.class, () -> Validator.validateStudentProfile(s));
        s.setYearOfStudy(2);
        assertDoesNotThrow(() -> Validator.validateStudentProfile(s));
    }

    @Test
    void qualificationYearMustBeRealistic() {
        Student s = new Student("Alex", "alex@example.com");
        s.setCourse("BSc Computing");
        s.getQualifications().add(new Qualification("A-Level Maths", "Some College", "Level 3", 1900));
        assertThrows(ValidationException.class, () -> Validator.validateStudentProfile(s));
    }

    @Test
    void careerNeedsSectorAndUniqueRequirements() {
        Skill java = new Skill(1, "Java", "Technical");
        Career c = new Career("Software Developer", null, "Builds software", 35000);
        assertThrows(ValidationException.class, () -> Validator.validateCareer(c), "no sector");
        c.setSector(new Sector(1, "Technology"));
        assertThrows(ValidationException.class, () -> Validator.validateCareer(c), "no requirements");
        c.getRequirements().add(new SkillRequirement(java, ProficiencyLevel.ADVANCED, 5));
        assertDoesNotThrow(() -> Validator.validateCareer(c));
        c.getRequirements().add(new SkillRequirement(java, ProficiencyLevel.NOVICE, 1));
        assertThrows(ValidationException.class, () -> Validator.validateCareer(c), "duplicate skill");
    }

    @Test
    void resourceUrlIsTrimmedAndChecked() throws Exception {
        LearningResource r = new LearningResource(new Skill(1, "SQL", "Technical"), "SQL Basics",
                "Example Academy", " https://example.com/sql ", ResourceType.ONLINE_COURSE);
        Validator.validateResource(r);
        assertEquals("https://example.com/sql", r.getUrl());
        r.setUrl("not a url");
        assertThrows(ValidationException.class, () -> Validator.validateResource(r));
    }
}

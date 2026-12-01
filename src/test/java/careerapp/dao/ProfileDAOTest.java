package careerapp.dao;

import careerapp.model.CareerAdviserAccount;
import careerapp.model.Skill;
import careerapp.model.StudentAccount;
import careerapp.model.StudentProfile;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ProfileDAOTest extends DaoTestBase {

    @Test
    public void noProfileUntilSaved() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        assertFalse(data.profiles().getProfile(s.getId()).isPresent());
    }

    @Test
    public void saveAndReloadFullProfile() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        StudentProfile p = new StudentProfile(s.getId());
        p.setCourse("BSc Computer Science");
        p.setYearOfStudy(2);
        p.setQualifications(List.of("A-Levels", "a-levels", " "));   // duplicate + blank are ignored
        p.setInterests(List.of("Programming", "Photography"));        // Photography is new
        p.getCareerPreferences().add(data.careers().findById(1).orElseThrow());
        p.rateSkill(data.skills().findByName("Java").orElseThrow(), 3);
        p.rateSkill(data.skills().findByName("SQL").orElseThrow(), 2);

        data.profiles().saveProfile(p);

        StudentProfile loaded = data.profiles().getProfile(s.getId()).orElseThrow();
        assertEquals("BSc Computer Science", loaded.getCourse());
        assertEquals(Integer.valueOf(2), loaded.getYearOfStudy());
        assertEquals(List.of("A-Levels"), loaded.getQualifications());
        assertEquals(2, loaded.getInterests().size());
        assertEquals("Software Developer", loaded.getCareerPreferences().get(0).getTitle());
        assertEquals(2, loaded.getSkillProficiencies().size());
        assertTrue(loaded.hasSkills());
    }

    @Test
    public void resavingReplacesOldValues() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        StudentProfile p = new StudentProfile(s.getId());
        p.rateSkill(data.skills().findByName("Java").orElseThrow(), 3);
        data.profiles().saveProfile(p);

        p.getSkillProficiencies().clear();
        p.setYearOfStudy(null);
        data.profiles().saveProfile(p);

        StudentProfile loaded = data.profiles().getProfile(s.getId()).orElseThrow();
        assertFalse(loaded.hasSkills());
        assertNull(loaded.getYearOfStudy());
    }

    @Test
    public void setSkillLevelCreatesThenUpdates() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        Skill java = data.skills().findByName("Java").orElseThrow();

        data.profiles().setSkillLevel(s.getId(), java, 2);
        data.profiles().setSkillLevel(s.getId(), java, 4);

        StudentProfile loaded = data.profiles().getProfile(s.getId()).orElseThrow();
        assertEquals(Integer.valueOf(4), loaded.getSkillProficiencies().get(java));
        assertTrue(data.profiles().removeSkill(s.getId(), java.getId()));
        assertFalse(data.profiles().removeSkill(s.getId(), java.getId()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void advisersCannotHaveProfiles() {
        CareerAdviserAccount a = newAdviser("A", "a@test.ac.uk");
        data.profiles().saveProfile(new StudentProfile(a.getId()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ratingOutsideScaleIsRejected() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        data.profiles().setSkillLevel(s.getId(), data.skills().findByName("Java").orElseThrow(), 0);
    }
}

package careerapp.dao;

import careerapp.db.DuplicateEntryException;
import careerapp.model.CareerProfile;
import careerapp.model.Skill;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CareerDAOTest extends DaoTestBase {

    @Test
    public void seededCareerLoadsWithRequirements() {
        CareerProfile dev = data.careers().findById(1).orElseThrow();
        assertEquals("Software Developer", dev.getTitle());
        assertEquals(5, dev.getSkillProficiencies().size());
        Skill java = data.skills().findByName("Java").orElseThrow();
        assertEquals(Integer.valueOf(4), dev.getSkillProficiencies().get(java));
        assertTrue(dev.getRequiredQualifications().contains("BSc Computer Science"));
        assertTrue(dev.getRelatedInterests().contains("Programming"));
    }

    @Test
    public void createWithNewSkillAndQualification() {
        CareerProfile c = new CareerProfile("Games Developer", "Builds video games.", "Creative");
        c.requireSkill(data.skills().findByName("Java").orElseThrow(), 3);
        c.requireSkill(new Skill("Unity", "Technical"), 4);           // new skill, created automatically
        c.getRequiredQualifications().add("BSc Games Design");          // new qualification
        c.getRelatedInterests().add("Gaming");

        int id = data.careers().create(c);

        CareerProfile loaded = data.careers().findById(id).orElseThrow();
        assertEquals(2, loaded.getSkillProficiencies().size());
        assertTrue(data.skills().findByName("unity").isPresent());
        assertEquals(List.of("BSc Games Design"), loaded.getRequiredQualifications());
    }

    @Test
    public void updateReplacesRequirements() {
        CareerProfile dev = data.careers().findById(1).orElseThrow();
        dev.getSkillProficiencies().clear();
        dev.requireSkill(data.skills().findByName("Python").orElseThrow(), 5);
        dev.setDescription("Changed");
        assertTrue(data.careers().update(dev));

        CareerProfile loaded = data.careers().findById(1).orElseThrow();
        assertEquals("Changed", loaded.getDescription());
        assertEquals(1, loaded.getSkillProficiencies().size());
    }

    @Test
    public void deleteRemovesCareer() {
        assertTrue(data.careers().delete(1));
        assertFalse(data.careers().findById(1).isPresent());
        assertEquals(8, data.careers().getCareers().size());
        assertFalse(data.careers().delete(999));
    }

    @Test(expected = DuplicateEntryException.class)
    public void duplicateTitleIsRejected() {
        data.careers().create(new CareerProfile("software developer", "", ""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void levelOutsideScaleIsRejected() {
        CareerProfile c = new CareerProfile("Bad Career", "", "");
        c.requireSkill(data.skills().findByName("Java").orElseThrow(), 9);
        data.careers().create(c);
    }

    @Test
    public void searchMatchesTitleOrSector() {
        assertEquals(2, data.careers().search("data").size());           // Data Analyst, Data Scientist
        assertEquals(1, data.careers().search("security").size());
    }
}

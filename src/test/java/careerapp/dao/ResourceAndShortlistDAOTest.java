package careerapp.dao;

import careerapp.model.LearningResource;
import careerapp.model.Skill;
import careerapp.model.StudentAccount;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ResourceAndShortlistDAOTest extends DaoTestBase {

    @Test
    public void findForReturnsResourcesPerGapSkill() {
        Skill java = data.skills().findByName("Java").orElseThrow();
        Skill stats = data.skills().findByName("Statistics").orElseThrow();

        Map<Skill, List<LearningResource>> found = data.resources().findFor(List.of(java, stats));

        assertEquals(2, found.size());
        assertEquals("Java Programming Fundamentals", found.get(java).get(0).getTitle());
        assertEquals(2, found.get(stats).size());   // Intro to Data Analysis + Statistics and Probability
        assertFalse(found.get(java).get(0).getLinks().isEmpty());
    }

    @Test
    public void findForWithNoGapsIsEmpty() {
        assertTrue(data.resources().findFor(List.of()).isEmpty());
    }

    @Test
    public void resourceCrud() {
        LearningResource r = new LearningResource("Kotlin Basics", "Intro to Kotlin", "Video");
        r.getLinks().add("https://kotlinlang.org/docs/");
        r.getSkills().add(data.skills().findByName("Java").orElseThrow());
        int id = data.resources().create(r);

        LearningResource loaded = data.resources().findById(id).orElseThrow();
        assertEquals("Video", loaded.getResourceType());
        assertEquals(1, loaded.getLinks().size());
        assertEquals("Java", loaded.getSkills().get(0).getName());

        loaded.setTitle("Kotlin for Java Developers");
        loaded.getLinks().clear();
        assertTrue(data.resources().update(loaded));
        assertTrue(data.resources().findById(id).orElseThrow().getLinks().isEmpty());

        assertTrue(data.resources().delete(id));
        assertFalse(data.resources().findById(id).isPresent());
    }

    @Test
    public void shortlistAddRemove() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");

        assertTrue(data.shortlist().saveToShortlist(s.getId(), 1));
        assertFalse(data.shortlist().saveToShortlist(s.getId(), 1));   // already there
        assertTrue(data.shortlist().saveToShortlist(s.getId(), 2));
        assertEquals(2, data.shortlist().getShortlist(s.getId()).size());
        assertTrue(data.shortlist().isShortlisted(s.getId(), 2));

        assertTrue(data.shortlist().removeFromShortlist(s.getId(), 1));
        assertFalse(data.shortlist().removeFromShortlist(s.getId(), 1));
        assertEquals(1, data.shortlist().getShortlist(s.getId()).size());
    }

    @Test
    public void deletingCareerRemovesItFromShortlists() {
        StudentAccount s = newStudent("S", "s@test.ac.uk");
        data.shortlist().saveToShortlist(s.getId(), 3);
        data.careers().delete(3);
        assertTrue(data.shortlist().getShortlist(s.getId()).isEmpty());
    }
}

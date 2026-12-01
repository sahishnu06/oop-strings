package careerapp.dao;

import careerapp.db.DataAccessException;
import careerapp.model.CareerProfile;
import careerapp.model.RecommendationResult;
import careerapp.model.RecommendationRun;
import careerapp.model.RunStatus;
import careerapp.model.Skill;
import careerapp.model.SkillComparison;
import careerapp.model.StudentAccount;
import careerapp.model.StudentProfile;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Checks the run lifecycle from the state machine diagram. */
public class RecommendationDAOTest extends DaoTestBase {

    private StudentAccount student;

    @Before
    public void setUpStudent() {
        student = newStudent("Test Student", "s@test.ac.uk");
        data.profiles().setSkillLevel(student.getId(), data.skills().findByName("Java").orElseThrow(), 3);
    }

    /** Builds a run the way the recommendation service would. */
    private RecommendationRun makeRun(double devScore, double analystScore) {
        CareerProfile dev = data.careers().findById(1).orElseThrow();
        CareerProfile analyst = data.careers().findById(2).orElseThrow();
        Skill java = data.skills().findByName("Java").orElseThrow();
        Skill sql = data.skills().findByName("SQL").orElseThrow();

        List<RecommendationResult> results = new ArrayList<>();
        results.add(new RecommendationResult(analyst, analystScore,
                List.of(new SkillComparison(sql, 0, 4))));
        results.add(new RecommendationResult(dev, devScore,
                List.of(new SkillComparison(java, 3, 4), new SkillComparison(sql, 3, 3))));
        results.get(0).setRank(2);
        results.get(1).setRank(1);
        return new RecommendationRun(student.getId(), "WeightedGap", results);
    }

    @Test
    public void saveRunStoresEverything() {
        RecommendationRun run = makeRun(72.5, 30);
        int runId = data.recommendations().saveRun(run);

        assertTrue(runId > 0);
        assertEquals(RunStatus.CURRENT, run.getStatus());
        assertNotNull(run.getCreatedAt());

        RecommendationRun loaded = data.recommendations().findRunById(runId).orElseThrow();
        assertEquals("Test Student", loaded.getStudentName());
        assertEquals("WeightedGap", loaded.getStrategy());
        assertEquals(2, loaded.getResults().size());

        RecommendationResult top = loaded.getResults().get(0);
        assertEquals(1, top.getRank());
        assertEquals("Software Developer", top.getCareer().getTitle());
        assertEquals(72.5, top.getScore(), 0.001);
        assertEquals(1, top.getMatchedSkills().size());
        assertEquals(1, top.getSkillGaps().size());
        assertEquals("Java", top.getSkillGaps().get(0).getSkill().getName());
    }

    @Test
    public void newRunArchivesThePreviousOne() {
        int first = data.recommendations().saveRun(makeRun(50, 40));
        int second = data.recommendations().saveRun(makeRun(60, 40));

        assertEquals(RunStatus.ARCHIVED, data.recommendations().findRunById(first).orElseThrow().getStatus());
        assertEquals(second, data.recommendations().getLatestRun(student.getId()).orElseThrow().getId());

        List<RecommendationRun> history = data.recommendations().getHistory(student.getId());
        assertEquals(2, history.size());
        assertEquals(second, history.get(0).getId());   // newest first
    }

    @Test
    public void profileChangeMakesRunOutdated() {
        int runId = data.recommendations().saveRun(makeRun(50, 40));
        data.profiles().setSkillLevel(student.getId(), data.skills().findByName("SQL").orElseThrow(), 4);
        assertEquals(RunStatus.OUTDATED, data.recommendations().findRunById(runId).orElseThrow().getStatus());

        // a stale run is still the "latest" one, so the GUI can show it with a warning
        assertEquals(runId, data.recommendations().getLatestRun(student.getId()).orElseThrow().getId());
    }

    @Test
    public void savingWholeProfileAlsoMakesRunOutdated() {
        int runId = data.recommendations().saveRun(makeRun(50, 40));
        StudentProfile p = data.profiles().getProfile(student.getId()).orElseThrow();
        p.setCourse("Changed");
        data.profiles().saveProfile(p);
        assertEquals(RunStatus.OUTDATED, data.recommendations().findRunById(runId).orElseThrow().getStatus());
    }

    @Test
    public void careerChangeMakesRunOutdated() {
        int runId = data.recommendations().saveRun(makeRun(50, 40));
        CareerProfile unrelated = data.careers().findById(5).orElseThrow();   // not in the run
        data.careers().update(unrelated);
        assertEquals(RunStatus.CURRENT, data.recommendations().findRunById(runId).orElseThrow().getStatus());

        CareerProfile dev = data.careers().findById(1).orElseThrow();        // in the run
        data.careers().update(dev);
        assertEquals(RunStatus.OUTDATED, data.recommendations().findRunById(runId).orElseThrow().getStatus());
    }

    @Test
    public void failedSaveRollsBackCompletely() {
        int good = data.recommendations().saveRun(makeRun(50, 40));

        RecommendationRun bad = makeRun(50, 40);
        bad.getResults().get(0).getCareer().setId(9999);   // career that doesn't exist
        try {
            data.recommendations().saveRun(bad);
            fail("Expected the save to fail");
        } catch (DataAccessException expected) {
            // ok
        }
        // the earlier run must not have been archived by the failed attempt
        assertEquals(RunStatus.CURRENT, data.recommendations().findRunById(good).orElseThrow().getStatus());
        assertEquals(1, data.recommendations().getHistory(student.getId()).size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void scoreOutside0To100IsRejected() {
        data.recommendations().saveRun(makeRun(150, 40));
    }

    @Test
    public void adviserSeesLatestRunPerStudent() {
        data.recommendations().saveRun(makeRun(50, 40));
        data.recommendations().saveRun(makeRun(55, 40));

        StudentAccount other = newStudent("Other Student", "o@test.ac.uk");
        RecommendationRun otherRun = makeRun(10, 20);
        otherRun.setStudentId(other.getId());
        data.recommendations().saveRun(otherRun);

        List<RecommendationRun> latest = data.recommendations().getLatestRunsForAllStudents();
        assertEquals(2, latest.size());
        assertEquals("Other Student", latest.get(0).getStudentName());
    }

    @Test
    public void noRunsYet() {
        assertFalse(data.recommendations().getLatestRun(student.getId()).isPresent());
        assertTrue(data.recommendations().getHistory(student.getId()).isEmpty());
    }
}

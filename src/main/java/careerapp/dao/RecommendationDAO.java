package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.CareerProfile;
import careerapp.model.RecommendationResult;
import careerapp.model.RecommendationRun;
import careerapp.model.RunStatus;
import careerapp.model.Skill;
import careerapp.model.SkillComparison;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stores recommendation runs and their results, and moves runs through the
 * states in the state machine diagram:
 *
 * <pre>
 *   saveRun()          new run -> CURRENT, previous runs -> ARCHIVED
 *   profileUpdated     CURRENT -> OUTDATED   (called by ProfileDAO)
 *   careerChanged      CURRENT -> OUTDATED   (called by CareerDAO)
 * </pre>
 */
public class RecommendationDAO extends BaseDao {

    private static final String SELECT_RUN =
            "SELECT r.run_id, r.student_id, u.name AS student_name, r.strategy, r.status, r.created_at "
                    + "FROM recommendation_runs r JOIN users u ON u.user_id = r.student_id ";

    public RecommendationDAO(DatabaseManager db) {
        super(db);
    }

    /**
     * Saves a run and all its results in one transaction. The student's
     * previous runs become ARCHIVED and the new one is CURRENT. If anything
     * fails, nothing is saved (the error / rollback() path in the state diagram).
     *
     * <p>Results are ranked by their rank field if set (1 = best); otherwise
     * by their order in the list. Ranks are stored as 1, 2, 3... with no gaps.</p>
     *
     * @return the new run's id (runId in the sequence diagram)
     */
    public int saveRun(RecommendationRun run) {
        validate(run);
        List<RecommendationResult> ordered = new ArrayList<>(run.getResults());
        ordered.sort(Comparator.comparingInt(r -> r.getRank() > 0 ? r.getRank() : Integer.MAX_VALUE));

        int runId = inTransaction("Could not save recommendations", c -> {
            executeUpdate(c, "UPDATE recommendation_runs SET status = 'ARCHIVED' "
                    + "WHERE student_id = ? AND status IN ('CURRENT', 'OUTDATED')", run.getStudentId());

            int newRunId = insertAndGetId(c,
                    "INSERT INTO recommendation_runs (student_id, strategy, status) VALUES (?, ?, 'CURRENT')",
                    run.getStudentId(), run.getStrategy().trim());

            for (int i = 0; i < ordered.size(); i++) {
                RecommendationResult result = ordered.get(i);
                result.setRank(i + 1);
                int resultId = insertAndGetId(c,
                        "INSERT INTO recommendation_results (run_id, career_id, score, rank) VALUES (?, ?, ?, ?)",
                        newRunId, result.getCareer().getId(), result.getScore(), result.getRank());
                result.setId(resultId);

                for (SkillComparison comp : result.getComparisons()) {
                    executeUpdate(c, "INSERT INTO result_skill_details "
                                    + "(result_id, skill_id, student_level, required_level) VALUES (?, ?, ?, ?)",
                            resultId, SkillDAO.resolveSkillId(c, comp.getSkill()),
                            comp.getStudentLevel(), comp.getRequiredLevel());
                }
            }

            run.setCreatedAt(parseTimestamp(queryList(c,
                    "SELECT created_at FROM recommendation_runs WHERE run_id = ?",
                    rs -> rs.getString(1), newRunId).get(0)));
            return newRunId;
        });

        run.setId(runId);
        run.setStatus(RunStatus.CURRENT);
        run.setResults(ordered);
        return runId;
    }

    /** The student's latest run that isn't archived (CURRENT or OUTDATED), if any. */
    public Optional<RecommendationRun> getLatestRun(int studentId) {
        List<RecommendationRun> runs = inTransaction("Could not load recommendations", c ->
                loadRuns(c, "WHERE r.student_id = ? AND r.status IN ('CURRENT', 'OUTDATED') "
                        + "ORDER BY r.run_id DESC LIMIT 1", studentId));
        return runs.isEmpty() ? Optional.empty() : Optional.of(runs.get(0));
    }

    /** Every run for the student, newest first (Recommendation History feature). */
    public List<RecommendationRun> getHistory(int studentId) {
        return inTransaction("Could not load history", c ->
                loadRuns(c, "WHERE r.student_id = ? ORDER BY r.run_id DESC", studentId));
    }

    public Optional<RecommendationRun> findRunById(int runId) {
        List<RecommendationRun> runs = inTransaction("Could not load run", c ->
                loadRuns(c, "WHERE r.run_id = ?", runId));
        return runs.isEmpty() ? Optional.empty() : Optional.of(runs.get(0));
    }

    /** For advisers: each student's latest non-archived run, newest first. */
    public List<RecommendationRun> getLatestRunsForAllStudents() {
        return inTransaction("Could not load student recommendations", c ->
                loadRuns(c, "WHERE r.status IN ('CURRENT', 'OUTDATED') ORDER BY r.run_id DESC"));
    }

    public boolean deleteRun(int runId) {
        return executeUpdate("DELETE FROM recommendation_runs WHERE run_id = ?", runId) == 1;
    }

    /** Marks the student's CURRENT run as OUTDATED. Returns how many runs changed (0 or 1). */
    public int markOutdatedForStudent(int studentId) {
        return inTransaction("Could not update run status", c -> markOutdatedForStudent(c, studentId));
    }

    /** Marks every CURRENT run that scored this career as OUTDATED. */
    public int markOutdatedForCareer(int careerId) {
        return inTransaction("Could not update run status", c -> markOutdatedForCareer(c, careerId));
    }

    // ------------------------------------------------------------------
    // Used inside other DAOs' transactions
    // ------------------------------------------------------------------

    static int markOutdatedForStudent(Connection c, int studentId) throws SQLException {
        return executeUpdate(c, "UPDATE recommendation_runs SET status = 'OUTDATED' "
                + "WHERE student_id = ? AND status = 'CURRENT'", studentId);
    }

    static int markOutdatedForCareer(Connection c, int careerId) throws SQLException {
        return executeUpdate(c, "UPDATE recommendation_runs SET status = 'OUTDATED' "
                + "WHERE status = 'CURRENT' AND run_id IN "
                + "(SELECT run_id FROM recommendation_results WHERE career_id = ?)", careerId);
    }

    // ------------------------------------------------------------------

    private static void validate(RecommendationRun run) {
        Objects.requireNonNull(run, "run");
        if (run.getStrategy() == null || run.getStrategy().isBlank()) {
            throw new IllegalArgumentException("Run must record which strategy produced it");
        }
        for (RecommendationResult r : run.getResults()) {
            if (r.getCareer() == null || r.getCareer().getId() <= 0) {
                throw new IllegalArgumentException("Every result must refer to a saved career");
            }
            if (Double.isNaN(r.getScore()) || r.getScore() < 0 || r.getScore() > 100) {
                throw new IllegalArgumentException("Score for " + r.getCareer() + " must be between 0 and 100");
            }
        }
    }

    private static List<RecommendationRun> loadRuns(Connection c, String whereAndOrder, Object... params)
            throws SQLException {
        Map<Integer, RecommendationRun> runs = new LinkedHashMap<>();
        for (RecommendationRun run : queryList(c, SELECT_RUN + whereAndOrder, rs -> {
            RecommendationRun r = new RecommendationRun(rs.getInt("student_id"), rs.getString("strategy"), null);
            r.setId(rs.getInt("run_id"));
            r.setStudentName(rs.getString("student_name"));
            r.setStatus(RunStatus.valueOf(rs.getString("status")));
            r.setCreatedAt(parseTimestamp(rs.getString("created_at")));
            return r;
        }, params)) {
            runs.put(run.getId(), run);
        }
        if (runs.isEmpty()) {
            return new ArrayList<>();
        }

        Object[] runIds = runs.keySet().toArray();
        String in = "(" + placeholders(runIds.length) + ")";

        Map<Integer, RecommendationResult> results = new LinkedHashMap<>();
        queryList(c, "SELECT res.result_id, res.run_id, res.score, res.rank, " + CareerDAO.CAREER_COLUMNS
                        + " FROM recommendation_results res JOIN careers c ON c.career_id = res.career_id "
                        + "WHERE res.run_id IN " + in + " ORDER BY res.run_id, res.rank",
                rs -> {
                    CareerProfile career = CareerDAO.mapCareerSummary(rs);
                    RecommendationResult result = new RecommendationResult(career, rs.getDouble("score"), null);
                    result.setId(rs.getInt("result_id"));
                    result.setRank(rs.getInt("rank"));
                    results.put(result.getId(), result);
                    runs.get(rs.getInt("run_id")).getResults().add(result);
                    return null;
                }, runIds);

        if (!results.isEmpty()) {
            Object[] resultIds = results.keySet().toArray();
            queryList(c, "SELECT d.result_id, d.student_level, d.required_level, s.skill_id, s.name, s.category "
                            + "FROM result_skill_details d JOIN skills s ON s.skill_id = d.skill_id "
                            + "WHERE d.result_id IN (" + placeholders(resultIds.length) + ") "
                            + "ORDER BY d.required_level DESC, s.name",
                    rs -> {
                        Skill skill = SkillDAO.mapSkill(rs);
                        results.get(rs.getInt("result_id")).getComparisons().add(
                                new SkillComparison(skill, rs.getInt("student_level"), rs.getInt("required_level")));
                        return null;
                    }, resultIds);
        }
        return new ArrayList<>(runs.values());
    }
}

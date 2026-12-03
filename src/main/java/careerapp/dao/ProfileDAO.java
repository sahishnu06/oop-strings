package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.CareerProfile;
import careerapp.model.Role;
import careerapp.model.Skill;
import careerapp.model.StudentProfile;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stores student profiles: course details, qualifications, interests,
 * career preferences and skill ratings (1-5).
 *
 * <p>Whenever a profile or a skill rating changes, the student's current
 * recommendation run is marked OUTDATED (profileUpdated event in the state
 * machine diagram), in the same transaction as the change.</p>
 */
public class ProfileDAO extends BaseDao {

    public ProfileDAO(DatabaseManager db) {
        super(db);
    }

    /**
     * Loads a student's full profile, or empty if they haven't created one.
     * This is the getProfile() call in the sequence diagram.
     */
    public Optional<StudentProfile> getProfile(int studentId) {
        return inTransaction("Could not load profile", c -> {
            List<StudentProfile> rows = queryList(c,
                    "SELECT student_id, course, year_of_study, updated_at FROM student_profiles WHERE student_id = ?",
                    rs -> {
                        StudentProfile p = new StudentProfile(rs.getInt("student_id"));
                        p.setCourse(rs.getString("course"));
                        int year = rs.getInt("year_of_study");
                        p.setYearOfStudy(rs.wasNull() ? null : year);
                        p.setUpdatedAt(parseTimestamp(rs.getString("updated_at")));
                        return p;
                    }, studentId);
            if (rows.isEmpty()) {
                return Optional.<StudentProfile>empty();
            }
            StudentProfile profile = rows.get(0);

            queryList(c, "SELECT s.skill_id, s.name, s.category, ss.proficiency FROM student_skills ss "
                            + "JOIN skills s ON s.skill_id = ss.skill_id WHERE ss.student_id = ? "
                            + "ORDER BY ss.proficiency DESC, s.name",
                    rs -> {
                        profile.rateSkill(SkillDAO.mapSkill(rs), rs.getInt("proficiency"));
                        return null;
                    }, studentId);

            profile.setQualifications(queryList(c,
                    "SELECT q.name FROM student_qualifications sq JOIN qualifications q "
                            + "ON q.qualification_id = sq.qualification_id WHERE sq.student_id = ? ORDER BY q.name",
                    rs -> rs.getString(1), studentId));

            profile.setInterests(queryList(c,
                    "SELECT i.name FROM student_interests si JOIN interests i "
                            + "ON i.interest_id = si.interest_id WHERE si.student_id = ? ORDER BY i.name",
                    rs -> rs.getString(1), studentId));

            profile.setCareerPreferences(queryList(c,
                    "SELECT " + CareerDAO.CAREER_COLUMNS + " FROM student_career_preferences p "
                            + "JOIN careers c ON c.career_id = p.career_id WHERE p.student_id = ? ORDER BY c.title",
                    CareerDAO::mapCareerSummary, studentId));

            return Optional.of(profile);
        });
    }

    public boolean hasProfile(int studentId) {
        return queryOne("SELECT 1 FROM student_profiles WHERE student_id = ?", rs -> true, studentId).isPresent();
    }

    /**
     * Creates the profile if it doesn't exist, otherwise replaces it.
     *
     * @throws IllegalArgumentException if the id isn't a student account or a rating is outside 1-5
     */
    public void saveProfile(StudentProfile profile) {
        Objects.requireNonNull(profile, "profile");
        profile.getSkillProficiencies().forEach(ProfileDAO::checkLevel);

        inTransaction("Could not save profile", c -> {
            ensureProfileRow(c, profile.getStudentId());
            executeUpdate(c,
                    "UPDATE student_profiles SET course = ?, year_of_study = ?, updated_at = CURRENT_TIMESTAMP "
                            + "WHERE student_id = ?",
                    profile.getCourse(), profile.getYearOfStudy(), profile.getStudentId());

            int id = profile.getStudentId();
            executeUpdate(c, "DELETE FROM student_skills WHERE student_id = ?", id);
            executeUpdate(c, "DELETE FROM student_qualifications WHERE student_id = ?", id);
            executeUpdate(c, "DELETE FROM student_interests WHERE student_id = ?", id);
            executeUpdate(c, "DELETE FROM student_career_preferences WHERE student_id = ?", id);

            for (Map.Entry<Skill, Integer> e : profile.getSkillProficiencies().entrySet()) {
                executeUpdate(c, "INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES (?, ?, ?)",
                        id, SkillDAO.resolveSkillId(c, e.getKey()), e.getValue());
            }
            for (String q : cleanNames(profile.getQualifications())) {
                executeUpdate(c, "INSERT INTO student_qualifications (student_id, qualification_id) VALUES (?, ?)",
                        id, findOrCreateLookupId(c, "qualifications", "qualification_id", q));
            }
            for (String i : cleanNames(profile.getInterests())) {
                executeUpdate(c, "INSERT INTO student_interests (student_id, interest_id) VALUES (?, ?)",
                        id, findOrCreateLookupId(c, "interests", "interest_id", i));
            }
            for (CareerProfile career : profile.getCareerPreferences()) {
                executeUpdate(c, "INSERT OR IGNORE INTO student_career_preferences (student_id, career_id) "
                        + "VALUES (?, ?)", id, career.getId());
            }

            RecommendationDAO.markOutdatedForStudent(c, id);
            return null;
        });
    }

    /**
     * Sets one skill rating without resaving the whole profile
     * (useful for progress tracking). Creates the profile if needed.
     */
    public void setSkillLevel(int studentId, Skill skill, int level) {
        Objects.requireNonNull(skill, "skill");
        checkLevel(skill, level);
        inTransaction("Could not save skill level", c -> {
            ensureProfileRow(c, studentId);
            executeUpdate(c,
                    "INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES (?, ?, ?) "
                            + "ON CONFLICT (student_id, skill_id) DO UPDATE SET proficiency = excluded.proficiency",
                    studentId, SkillDAO.resolveSkillId(c, skill), level);
            touchAndOutdate(c, studentId);
            return null;
        });
    }

    /** Removes one skill from the student's profile. Returns false if they didn't have it. */
    public boolean removeSkill(int studentId, int skillId) {
        return inTransaction("Could not remove skill", c -> {
            boolean removed = executeUpdate(c,
                    "DELETE FROM student_skills WHERE student_id = ? AND skill_id = ?", studentId, skillId) == 1;
            if (removed) {
                touchAndOutdate(c, studentId);
            }
            return removed;
        });
    }

    /** Deletes the profile and everything in it. The account itself stays. */
    public boolean deleteProfile(int studentId) {
        return executeUpdate("DELETE FROM student_profiles WHERE student_id = ?", studentId) == 1;
    }

    // ------------------------------------------------------------------

    private static void checkLevel(Skill skill, Integer level) {
        if (level == null || level < Skill.MIN_LEVEL || level > Skill.MAX_LEVEL) {
            throw new IllegalArgumentException("Rating for " + skill + " must be between 1 and 5");
        }
    }

    /** Makes sure a student_profiles row exists and that the id belongs to a student. */
    private static void ensureProfileRow(Connection c, int studentId) throws SQLException {
        List<String> roles = queryList(c, "SELECT role FROM users WHERE user_id = ?",
                rs -> rs.getString(1), studentId);
        if (roles.isEmpty()) {
            throw new IllegalArgumentException("No user with id " + studentId);
        }
        if (!Role.STUDENT.name().equals(roles.get(0))) {
            throw new IllegalArgumentException("Only student accounts can have a profile");
        }
        executeUpdate(c, "INSERT OR IGNORE INTO student_profiles (student_id) VALUES (?)", studentId);
    }

    private static void touchAndOutdate(Connection c, int studentId) throws SQLException {
        executeUpdate(c, "UPDATE student_profiles SET updated_at = CURRENT_TIMESTAMP WHERE student_id = ?", studentId);
        RecommendationDAO.markOutdatedForStudent(c, studentId);
    }
}

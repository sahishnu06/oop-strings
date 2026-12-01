package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.CareerProfile;

import java.util.List;

/** A student's saved careers. Method names match the class diagram. */
public class ShortlistDAO extends BaseDao {

    public ShortlistDAO(DatabaseManager db) {
        super(db);
    }

    /** Adds a career. Returns false if it was already on the shortlist. */
    public boolean saveToShortlist(int studentId, int careerId) {
        return executeUpdate("INSERT OR IGNORE INTO shortlist (student_id, career_id) VALUES (?, ?)",
                studentId, careerId) == 1;
    }

    /** Removes a career. Returns false if it wasn't on the shortlist. */
    public boolean removeFromShortlist(int studentId, int careerId) {
        return executeUpdate("DELETE FROM shortlist WHERE student_id = ? AND career_id = ?",
                studentId, careerId) == 1;
    }

    /** The student's shortlisted careers, most recently added first (without skill details). */
    public List<CareerProfile> getShortlist(int studentId) {
        return queryList("SELECT " + CareerDAO.CAREER_COLUMNS + " FROM shortlist s "
                        + "JOIN careers c ON c.career_id = s.career_id "
                        + "WHERE s.student_id = ? ORDER BY s.added_at DESC, c.title",
                CareerDAO::mapCareerSummary, studentId);
    }

    public boolean isShortlisted(int studentId, int careerId) {
        return queryOne("SELECT 1 FROM shortlist WHERE student_id = ? AND career_id = ?",
                rs -> true, studentId, careerId).isPresent();
    }
}

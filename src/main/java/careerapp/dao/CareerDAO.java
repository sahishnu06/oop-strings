package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.CareerProfile;
import careerapp.model.Skill;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stores career profiles together with their required skills (and levels),
 * qualifications and related interests. Child rows are always saved in the
 * same transaction as the career, so a career is never half-saved.
 */
public class CareerDAO extends BaseDao implements CrudDao<CareerProfile> {

    static final String CAREER_COLUMNS = "c.career_id, c.title, c.description, c.sector, c.updated_at";

    public CareerDAO(DatabaseManager db) {
        super(db);
    }

    /** @throws careerapp.db.DuplicateEntryException if the title is already used */
    @Override
    public int create(CareerProfile career) {
        validate(career);
        int id = inTransaction("Could not create career", c -> {
            int newId = insertAndGetId(c,
                    "INSERT INTO careers (title, description, sector) VALUES (?, ?, ?)",
                    career.getTitle().trim(), career.getDescription(), career.getSector());
            saveChildren(c, newId, career);
            return newId;
        });
        career.setId(id);
        return id;
    }

    @Override
    public Optional<CareerProfile> findById(int id) {
        List<CareerProfile> found = inTransaction("Could not load career",
                c -> loadCareers(c, "WHERE c.career_id = ?", id));
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    /**
     * Every career with its full requirements, ordered by title.
     * This is the getCareers() call in the sequence diagram.
     */
    public List<CareerProfile> getCareers() {
        return inTransaction("Could not load careers", c -> loadCareers(c, ""));
    }

    @Override
    public List<CareerProfile> findAll() {
        return getCareers();
    }

    /** Careers whose title or sector contains the text (for a search box). */
    public List<CareerProfile> search(String text) {
        String like = "%" + (text == null ? "" : text.trim()) + "%";
        return inTransaction("Could not search careers",
                c -> loadCareers(c, "WHERE c.title LIKE ? OR c.sector LIKE ?", like, like));
    }

    /**
     * Replaces the career's details and requirements. Any recommendation
     * runs that scored this career are marked OUTDATED (careerChanged event).
     */
    @Override
    public boolean update(CareerProfile career) {
        validate(career);
        return inTransaction("Could not update career", c -> {
            int changed = executeUpdate(c,
                    "UPDATE careers SET title = ?, description = ?, sector = ?, updated_at = CURRENT_TIMESTAMP "
                            + "WHERE career_id = ?",
                    career.getTitle().trim(), career.getDescription(), career.getSector(), career.getId());
            if (changed == 0) {
                return false;
            }
            executeUpdate(c, "DELETE FROM career_skills WHERE career_id = ?", career.getId());
            executeUpdate(c, "DELETE FROM career_qualifications WHERE career_id = ?", career.getId());
            executeUpdate(c, "DELETE FROM career_interests WHERE career_id = ?", career.getId());
            saveChildren(c, career.getId(), career);
            RecommendationDAO.markOutdatedForCareer(c, career.getId());
            return true;
        });
    }

    /**
     * Deletes the career. Its requirements, shortlist entries and history
     * results go with it (cascade); affected runs are marked OUTDATED first.
     */
    @Override
    public boolean delete(int id) {
        return inTransaction("Could not delete career", c -> {
            RecommendationDAO.markOutdatedForCareer(c, id);
            return executeUpdate(c, "DELETE FROM careers WHERE career_id = ?", id) == 1;
        });
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private static void validate(CareerProfile career) {
        Objects.requireNonNull(career, "career");
        if (career.getTitle() == null || career.getTitle().isBlank()) {
            throw new IllegalArgumentException("Career title is required");
        }
        career.getSkillProficiencies().forEach((skill, level) -> {
            if (level == null || level < Skill.MIN_LEVEL || level > Skill.MAX_LEVEL) {
                throw new IllegalArgumentException(
                        "Required level for " + skill + " must be between 1 and 5");
            }
        });
    }

    private static void saveChildren(Connection c, int careerId, CareerProfile career) throws SQLException {
        for (Map.Entry<Skill, Integer> e : career.getSkillProficiencies().entrySet()) {
            int skillId = SkillDAO.resolveSkillId(c, e.getKey());
            executeUpdate(c,
                    "INSERT INTO career_skills (career_id, skill_id, required_level) VALUES (?, ?, ?)",
                    careerId, skillId, e.getValue());
        }
        for (String q : cleanNames(career.getRequiredQualifications())) {
            int qId = findOrCreateLookupId(c, "qualifications", "qualification_id", q);
            executeUpdate(c, "INSERT INTO career_qualifications (career_id, qualification_id) VALUES (?, ?)",
                    careerId, qId);
        }
        for (String i : cleanNames(career.getRelatedInterests())) {
            int iId = findOrCreateLookupId(c, "interests", "interest_id", i);
            executeUpdate(c, "INSERT INTO career_interests (career_id, interest_id) VALUES (?, ?)",
                    careerId, iId);
        }
    }

    /**
     * Loads careers matching the WHERE clause with all their child rows.
     * Uses one query per child table (not one per career) to stay fast.
     */
    static List<CareerProfile> loadCareers(Connection c, String where, Object... params) throws SQLException {
        Map<Integer, CareerProfile> byId = new LinkedHashMap<>();
        for (CareerProfile cp : queryList(c,
                "SELECT " + CAREER_COLUMNS + " FROM careers c " + where + " ORDER BY c.title",
                CareerDAO::mapCareerSummary, params)) {
            byId.put(cp.getId(), cp);
        }
        if (byId.isEmpty()) {
            return new ArrayList<>();
        }

        Object[] ids = byId.keySet().toArray();
        String in = "(" + placeholders(ids.length) + ")";

        queryList(c, "SELECT cs.career_id, cs.required_level, s.skill_id, s.name, s.category "
                        + "FROM career_skills cs JOIN skills s ON s.skill_id = cs.skill_id "
                        + "WHERE cs.career_id IN " + in + " ORDER BY cs.required_level DESC, s.name",
                rs -> {
                    byId.get(rs.getInt("career_id")).requireSkill(SkillDAO.mapSkill(rs), rs.getInt("required_level"));
                    return null;
                }, ids);

        queryList(c, "SELECT cq.career_id, q.name FROM career_qualifications cq "
                        + "JOIN qualifications q ON q.qualification_id = cq.qualification_id "
                        + "WHERE cq.career_id IN " + in + " ORDER BY q.name",
                rs -> byId.get(rs.getInt("career_id")).getRequiredQualifications().add(rs.getString("name")),
                ids);

        queryList(c, "SELECT ci.career_id, i.name FROM career_interests ci "
                        + "JOIN interests i ON i.interest_id = ci.interest_id "
                        + "WHERE ci.career_id IN " + in + " ORDER BY i.name",
                rs -> byId.get(rs.getInt("career_id")).getRelatedInterests().add(rs.getString("name")),
                ids);

        return new ArrayList<>(byId.values());
    }

    /** Career without its requirements - used for shortlists, preferences and history. */
    static CareerProfile mapCareerSummary(ResultSet rs) throws SQLException {
        CareerProfile cp = new CareerProfile(rs.getInt("career_id"), rs.getString("title"),
                rs.getString("description"), rs.getString("sector"));
        cp.setUpdatedAt(parseTimestamp(rs.getString("updated_at")));
        return cp;
    }
}

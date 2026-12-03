package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.Skill;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Stores the master list of skills that students rate and careers require. */
public class SkillDAO extends BaseDao implements CrudDao<Skill> {

    private static final String SELECT_SKILL = "SELECT skill_id, name, category FROM skills ";

    public SkillDAO(DatabaseManager db) {
        super(db);
    }

    /** @throws careerapp.db.DuplicateEntryException if a skill with that name exists */
    @Override
    public int create(Skill skill) {
        Objects.requireNonNull(skill, "skill");
        int id = inTransaction("Could not create skill", c ->
                insertAndGetId(c, "INSERT INTO skills (name, category) VALUES (?, ?)",
                        skill.getName().trim(), categoryOrDefault(skill)));
        skill.setId(id);
        return id;
    }

    @Override
    public Optional<Skill> findById(int id) {
        return queryOne(SELECT_SKILL + "WHERE skill_id = ?", SkillDAO::mapSkill, id);
    }

    public Optional<Skill> findByName(String name) {
        if (name == null) return Optional.empty();
        return queryOne(SELECT_SKILL + "WHERE name = ?", SkillDAO::mapSkill, name.trim());
    }

    /** All skills, grouped by category then name - handy for combo boxes. */
    @Override
    public List<Skill> findAll() {
        return queryList(SELECT_SKILL + "ORDER BY category, name", SkillDAO::mapSkill);
    }

    @Override
    public boolean update(Skill skill) {
        Objects.requireNonNull(skill, "skill");
        return executeUpdate("UPDATE skills SET name = ?, category = ? WHERE skill_id = ?",
                skill.getName().trim(), categoryOrDefault(skill), skill.getId()) == 1;
    }

    /** Also removes the skill from every career, student and resource (cascade). */
    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM skills WHERE skill_id = ?", id) == 1;
    }

    // ------------------------------------------------------------------
    // Shared with other DAOs
    // ------------------------------------------------------------------

    static Skill mapSkill(ResultSet rs) throws SQLException {
        return new Skill(rs.getInt("skill_id"), rs.getString("name"), rs.getString("category"));
    }

    /**
     * Returns the database id for a skill. Uses its id if it already has one,
     * otherwise finds it by name, creating it if it is new.
     */
    static int resolveSkillId(Connection c, Skill skill) throws SQLException {
        if (skill.getId() > 0) {
            return skill.getId();
        }
        executeUpdate(c, "INSERT OR IGNORE INTO skills (name, category) VALUES (?, ?)",
                skill.getName().trim(), categoryOrDefault(skill));
        int id = queryList(c, "SELECT skill_id FROM skills WHERE name = ?",
                rs -> rs.getInt(1), skill.getName().trim()).get(0);
        skill.setId(id);
        return id;
    }

    private static String categoryOrDefault(Skill skill) {
        String cat = skill.getCategory();
        return cat == null || cat.isBlank() ? "General" : cat.trim();
    }
}

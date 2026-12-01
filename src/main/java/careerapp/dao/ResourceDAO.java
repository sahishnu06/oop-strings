package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.LearningResource;
import careerapp.model.Skill;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Stores learning resources, their links and the skills they help with,
 * and finds resources for a student's skill gaps.
 */
public class ResourceDAO extends BaseDao implements CrudDao<LearningResource> {

    private static final String SELECT_RESOURCE =
            "SELECT r.resource_id, r.title, r.description, r.resource_type FROM learning_resources r ";

    public ResourceDAO(DatabaseManager db) {
        super(db);
    }

    @Override
    public int create(LearningResource resource) {
        validate(resource);
        int id = inTransaction("Could not create resource", c -> {
            int newId = insertAndGetId(c,
                    "INSERT INTO learning_resources (title, description, resource_type) VALUES (?, ?, ?)",
                    resource.getTitle().trim(), resource.getDescription(), resource.getResourceType());
            saveChildren(c, newId, resource);
            return newId;
        });
        resource.setId(id);
        return id;
    }

    @Override
    public Optional<LearningResource> findById(int id) {
        List<LearningResource> found = inTransaction("Could not load resource",
                c -> load(c, "WHERE r.resource_id = ?", id));
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    @Override
    public List<LearningResource> findAll() {
        return inTransaction("Could not load resources", c -> load(c, ""));
    }

    @Override
    public boolean update(LearningResource resource) {
        validate(resource);
        return inTransaction("Could not update resource", c -> {
            int changed = executeUpdate(c,
                    "UPDATE learning_resources SET title = ?, description = ?, resource_type = ? WHERE resource_id = ?",
                    resource.getTitle().trim(), resource.getDescription(), resource.getResourceType(),
                    resource.getId());
            if (changed == 0) {
                return false;
            }
            executeUpdate(c, "DELETE FROM resource_links WHERE resource_id = ?", resource.getId());
            executeUpdate(c, "DELETE FROM resource_skills WHERE resource_id = ?", resource.getId());
            saveChildren(c, resource.getId(), resource);
            return true;
        });
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM learning_resources WHERE resource_id = ?", id) == 1;
    }

    /**
     * Finds learning resources for each skill gap.
     * This is the findFor(gaps) call in the sequence diagram.
     *
     * @param gapSkills the skills the student is short in (must come from the database, i.e. have ids)
     * @return each skill mapped to its resources, in the order the skills were given;
     *         a skill with no resources maps to an empty list
     */
    public Map<Skill, List<LearningResource>> findFor(Collection<Skill> gapSkills) {
        Map<Skill, List<LearningResource>> result = new LinkedHashMap<>();
        if (gapSkills == null || gapSkills.isEmpty()) {
            return result;
        }
        Map<Integer, Skill> byId = new LinkedHashMap<>();
        for (Skill s : gapSkills) {
            result.put(s, new ArrayList<>());
            if (s.getId() > 0) byId.put(s.getId(), s);
        }
        if (byId.isEmpty()) {
            return result;
        }

        Object[] ids = byId.keySet().toArray();
        inTransaction("Could not find resources", c -> {
            // Which resources match which skills
            Map<Integer, List<Integer>> skillToResourceIds = new LinkedHashMap<>();
            queryList(c, "SELECT skill_id, resource_id FROM resource_skills WHERE skill_id IN ("
                            + placeholders(ids.length) + ")",
                    rs -> skillToResourceIds.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>())
                            .add(rs.getInt(2)),
                    ids);
            if (skillToResourceIds.isEmpty()) {
                return null;
            }
            // Load each matching resource once, then share it between skills
            Object[] resourceIds = skillToResourceIds.values().stream()
                    .flatMap(List::stream).distinct().toArray();
            Map<Integer, LearningResource> resources = new LinkedHashMap<>();
            for (LearningResource r : load(c, "WHERE r.resource_id IN (" + placeholders(resourceIds.length) + ")",
                    resourceIds)) {
                resources.put(r.getId(), r);
            }
            skillToResourceIds.forEach((skillId, rIds) -> {
                List<LearningResource> list = result.get(byId.get(skillId));
                rIds.stream().map(resources::get).filter(Objects::nonNull).forEach(list::add);
            });
            return null;
        });
        return result;
    }

    // ------------------------------------------------------------------

    private static void validate(LearningResource resource) {
        Objects.requireNonNull(resource, "resource");
        if (resource.getTitle() == null || resource.getTitle().isBlank()) {
            throw new IllegalArgumentException("Resource title is required");
        }
    }

    private static void saveChildren(Connection c, int resourceId, LearningResource resource) throws SQLException {
        for (String url : cleanNames(resource.getLinks())) {
            executeUpdate(c, "INSERT INTO resource_links (resource_id, url) VALUES (?, ?)", resourceId, url);
        }
        for (Skill skill : resource.getSkills()) {
            executeUpdate(c, "INSERT OR IGNORE INTO resource_skills (resource_id, skill_id) VALUES (?, ?)",
                    resourceId, SkillDAO.resolveSkillId(c, skill));
        }
    }

    private static List<LearningResource> load(Connection c, String where, Object... params) throws SQLException {
        Map<Integer, LearningResource> byId = new LinkedHashMap<>();
        for (LearningResource r : queryList(c, SELECT_RESOURCE + where + " ORDER BY r.title",
                rs -> new LearningResource(rs.getInt("resource_id"), rs.getString("title"),
                        rs.getString("description"), rs.getString("resource_type")),
                params)) {
            byId.put(r.getId(), r);
        }
        if (byId.isEmpty()) {
            return new ArrayList<>();
        }
        Object[] ids = byId.keySet().toArray();
        String in = "(" + placeholders(ids.length) + ")";

        queryList(c, "SELECT resource_id, url FROM resource_links WHERE resource_id IN " + in + " ORDER BY link_id",
                rs -> byId.get(rs.getInt(1)).getLinks().add(rs.getString(2)), ids);

        queryList(c, "SELECT rs.resource_id, s.skill_id, s.name, s.category FROM resource_skills rs "
                        + "JOIN skills s ON s.skill_id = rs.skill_id WHERE rs.resource_id IN " + in
                        + " ORDER BY s.name",
                rs -> byId.get(rs.getInt("resource_id")).getSkills().add(SkillDAO.mapSkill(rs)), ids);

        return new ArrayList<>(byId.values());
    }
}

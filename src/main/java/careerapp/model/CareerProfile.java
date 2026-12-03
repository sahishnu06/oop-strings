package careerapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A career that students can be matched against. The required skills map
 * holds each skill and the minimum proficiency (1-5) the career expects.
 */
public class CareerProfile {

    private int id;
    private String title;
    private String description = "";
    private String sector = "";
    private Map<Skill, Integer> skillProficiencies = new LinkedHashMap<>();
    private List<String> relatedInterests = new ArrayList<>();
    private List<String> requiredQualifications = new ArrayList<>();
    private LocalDateTime updatedAt;

    public CareerProfile(int id, String title, String description, String sector) {
        this.id = id;
        this.title = title;
        this.description = description == null ? "" : description;
        this.sector = sector == null ? "" : sector;
    }

    public CareerProfile(String title, String description, String sector) {
        this(0, title, description, sector);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public Map<Skill, Integer> getSkillProficiencies() { return skillProficiencies; }
    public void setSkillProficiencies(Map<Skill, Integer> skillProficiencies) {
        this.skillProficiencies = skillProficiencies == null ? new LinkedHashMap<>() : skillProficiencies;
    }

    /** Adds or replaces the required level for one skill. */
    public void requireSkill(Skill skill, int level) {
        skillProficiencies.put(skill, level);
    }

    public List<String> getRelatedInterests() { return relatedInterests; }
    public void setRelatedInterests(List<String> relatedInterests) {
        this.relatedInterests = relatedInterests == null ? new ArrayList<>() : relatedInterests;
    }

    public List<String> getRequiredQualifications() { return requiredQualifications; }
    public void setRequiredQualifications(List<String> requiredQualifications) {
        this.requiredQualifications = requiredQualifications == null ? new ArrayList<>() : requiredQualifications;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return title;
    }
}

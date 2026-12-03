package careerapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A course, workshop, book or video that helps a student improve one or
 * more skills. Linked to skills so that it can be suggested for skill gaps.
 */
public class LearningResource {

    private int id;
    private String title;
    private String description = "";
    private String resourceType = "Course";
    private List<String> links = new ArrayList<>();
    private List<Skill> skills = new ArrayList<>();

    public LearningResource(int id, String title, String description, String resourceType) {
        this.id = id;
        this.title = title;
        this.description = description == null ? "" : description;
        this.resourceType = resourceType == null || resourceType.isBlank() ? "Course" : resourceType;
    }

    public LearningResource(String title, String description, String resourceType) {
        this(0, title, description, resourceType);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public List<String> getLinks() { return links; }
    public void setLinks(List<String> links) {
        this.links = links == null ? new ArrayList<>() : links;
    }

    /** The skills this resource helps to develop. */
    public List<Skill> getSkills() { return skills; }
    public void setSkills(List<Skill> skills) {
        this.skills = skills == null ? new ArrayList<>() : skills;
    }

    @Override
    public String toString() {
        return title + " (" + resourceType + ")";
    }
}

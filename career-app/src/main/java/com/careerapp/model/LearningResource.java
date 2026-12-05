package com.careerapp.model;

/** A learning or development resource that helps a student improve one skill. */
public class LearningResource extends Entity {
    private Skill skill;
    private String title;
    private String provider;
    private String url;
    private ResourceType type;

    public LearningResource(Skill skill, String title, String provider, String url, ResourceType type) {
        this.skill = skill;
        this.title = title;
        this.provider = provider;
        this.url = url;
        this.type = type;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public ResourceType getType() {
        return type;
    }

    public void setType(ResourceType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return title + " - " + provider + " (" + type + ")";
    }
}

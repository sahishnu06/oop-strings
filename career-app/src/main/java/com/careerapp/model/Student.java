package com.careerapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A student user with a personal profile: course details, qualifications,
 * interests, preferred career sectors and self-rated skills.
 */
public class Student extends User {
    private static final Set<Permission> PERMISSIONS = Collections.unmodifiableSet(EnumSet.of(
            Permission.MANAGE_OWN_PROFILE, Permission.GENERATE_RECOMMENDATIONS,
            Permission.MANAGE_SHORTLIST, Permission.BROWSE_CAREERS));

    private String course = "";
    private int yearOfStudy = 1;
    private final List<Qualification> qualifications = new ArrayList<>();
    private final List<Interest> interests = new ArrayList<>();
    private final List<Sector> preferredSectors = new ArrayList<>();
    private final List<SkillRating> skills = new ArrayList<>();

    public Student(String fullName, String email) {
        super(fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    @Override
    public Set<Permission> getPermissions() {
        return PERMISSIONS;
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + ". Build your profile and discover careers that suit you.";
    }

    /**
     * @param skill the skill to look up
     * @return the student's proficiency in that skill, or {@link ProficiencyLevel#NONE} if unrated
     */
    public ProficiencyLevel getProficiency(Skill skill) {
        return findRating(skill).map(SkillRating::getLevel).orElse(ProficiencyLevel.NONE);
    }

    /** Adds a new skill rating or updates the existing one for the same skill. */
    public void rateSkill(Skill skill, ProficiencyLevel level) {
        Optional<SkillRating> existing = findRating(skill);
        if (existing.isPresent()) {
            existing.get().setLevel(level);
        } else {
            skills.add(new SkillRating(skill, level));
        }
    }

    public void removeSkill(Skill skill) {
        skills.removeIf(r -> r.getSkill().getId() == skill.getId());
    }

    private Optional<SkillRating> findRating(Skill skill) {
        return skills.stream().filter(r -> r.getSkill().getId() == skill.getId()).findFirst();
    }

    public boolean hasSkills() {
        return skills.stream().anyMatch(r -> r.getLevel() != ProficiencyLevel.NONE);
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course == null ? "" : course.trim();
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public List<Qualification> getQualifications() {
        return qualifications;
    }

    public List<Interest> getInterests() {
        return interests;
    }

    public List<Sector> getPreferredSectors() {
        return preferredSectors;
    }

    public List<SkillRating> getSkills() {
        return skills;
    }

    public void setQualifications(List<Qualification> list) {
        qualifications.clear();
        qualifications.addAll(list);
    }

    public void setInterests(List<Interest> list) {
        interests.clear();
        interests.addAll(list);
    }

    public void setPreferredSectors(List<Sector> list) {
        preferredSectors.clear();
        preferredSectors.addAll(list);
    }

    public void setSkills(List<SkillRating> list) {
        skills.clear();
        skills.addAll(list);
    }
}

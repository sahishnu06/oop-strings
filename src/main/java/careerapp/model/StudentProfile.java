package careerapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A student's personal profile: qualifications, interests, career
 * preferences and self-rated skills (1 = beginner ... 5 = expert).
 * One profile belongs to exactly one StudentAccount (same id).
 */
public class StudentProfile {

    private int studentId;
    private String course = "";
    private Integer yearOfStudy;               // optional
    private List<String> qualifications = new ArrayList<>();
    private List<String> interests = new ArrayList<>();
    private List<CareerProfile> careerPreferences = new ArrayList<>();
    private Map<Skill, Integer> skillProficiencies = new LinkedHashMap<>();
    private LocalDateTime updatedAt;

    public StudentProfile(int studentId) {
        this.studentId = studentId;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course == null ? "" : course; }

    public Integer getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(Integer yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    public List<String> getQualifications() { return qualifications; }
    public void setQualifications(List<String> qualifications) {
        this.qualifications = qualifications == null ? new ArrayList<>() : qualifications;
    }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) {
        this.interests = interests == null ? new ArrayList<>() : interests;
    }

    public List<CareerProfile> getCareerPreferences() { return careerPreferences; }
    public void setCareerPreferences(List<CareerProfile> careerPreferences) {
        this.careerPreferences = careerPreferences == null ? new ArrayList<>() : careerPreferences;
    }

    public Map<Skill, Integer> getSkillProficiencies() { return skillProficiencies; }
    public void setSkillProficiencies(Map<Skill, Integer> skillProficiencies) {
        this.skillProficiencies = skillProficiencies == null ? new LinkedHashMap<>() : skillProficiencies;
    }

    /** Adds or replaces the student's rating for one skill. */
    public void rateSkill(Skill skill, int level) {
        skillProficiencies.put(skill, level);
    }

    /** True when the student has rated at least one skill (the sequence diagram's [no skills] check). */
    public boolean hasSkills() {
        return !skillProficiencies.isEmpty();
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

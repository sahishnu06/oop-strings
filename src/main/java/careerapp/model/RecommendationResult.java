package careerapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One recommended career inside a run: its suitability score (0-100),
 * its position in the ranking and the skill-by-skill comparison.
 */
public class RecommendationResult {

    private int id;
    private CareerProfile career;
    private double score;
    private int rank;
    private List<SkillComparison> comparisons = new ArrayList<>();

    public RecommendationResult(CareerProfile career, double score, List<SkillComparison> comparisons) {
        this.career = career;
        this.score = score;
        this.comparisons = comparisons == null ? new ArrayList<>() : comparisons;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public CareerProfile getCareer() { return career; }
    public void setCareer(CareerProfile career) { this.career = career; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    /** 1 = best match. Set by the service when it ranks the results. */
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public List<SkillComparison> getComparisons() { return comparisons; }
    public void setComparisons(List<SkillComparison> comparisons) {
        this.comparisons = comparisons == null ? new ArrayList<>() : comparisons;
    }

    /** Skills where the student already meets the requirement. */
    public List<SkillComparison> getMatchedSkills() {
        return comparisons.stream().filter(c -> !c.isGap()).toList();
    }

    /** Skills where the student is below the required level. */
    public List<SkillComparison> getSkillGaps() {
        return comparisons.stream().filter(SkillComparison::isGap).toList();
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%.1f%%)", rank, career, score);
    }
}

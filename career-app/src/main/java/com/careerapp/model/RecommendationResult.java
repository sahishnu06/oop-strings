package com.careerapp.model;

import java.util.List;

/** One career's place within a recommendation run: its score, rank and skill comparisons. */
public class RecommendationResult {
    private final Career career;
    private final double score;
    private int rank;
    private final List<SkillComparison> comparisons;

    public RecommendationResult(Career career, double score, List<SkillComparison> comparisons) {
        this.career = career;
        this.score = score;
        this.comparisons = List.copyOf(comparisons);
    }

    public Career getCareer() {
        return career;
    }

    /** @return suitability score from 0 to 100 */
    public double getScore() {
        return score;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public List<SkillComparison> getComparisons() {
        return comparisons;
    }

    public List<SkillComparison> getMatchedSkills() {
        return comparisons.stream().filter(SkillComparison::isMet).toList();
    }

    public List<SkillComparison> getSkillGaps() {
        return comparisons.stream().filter(c -> !c.isMet()).toList();
    }

    /** @return a qualitative band for the score, used in the GUI */
    public String getMatchBand() {
        if (score >= 75) return "Strong match";
        if (score >= 50) return "Good match";
        if (score >= 30) return "Partial match";
        return "Weak match";
    }
}

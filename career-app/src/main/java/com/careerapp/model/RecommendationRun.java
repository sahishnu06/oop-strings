package com.careerapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A saved set of recommendations generated for one student at one point in time. */
public class RecommendationRun extends Entity {
    private final int studentId;
    private final String studentName;
    private final String strategyName;
    private final LocalDateTime createdAt;
    private final List<RecommendationResult> results = new ArrayList<>();

    public RecommendationRun(int studentId, String studentName, String strategyName, LocalDateTime createdAt) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.strategyName = strategyName;
        this.createdAt = createdAt;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<RecommendationResult> getResults() {
        return results;
    }

    /** @return the highest-ranked result, or null when the run is empty */
    public RecommendationResult getTopResult() {
        return results.isEmpty() ? null : results.get(0);
    }
}

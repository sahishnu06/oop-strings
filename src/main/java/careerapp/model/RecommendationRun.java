package careerapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * One "Generate recommendations" click: which student, which strategy,
 * when, its status, and the ranked results. Stored so students can see
 * their history and advisers can review them.
 */
public class RecommendationRun {

    private int id;
    private int studentId;
    private String studentName;   // filled in when loaded, for the adviser view
    private String strategy;      // name of the RecommendationStrategy used
    private RunStatus status = RunStatus.CURRENT;
    private LocalDateTime createdAt;
    private List<RecommendationResult> results = new ArrayList<>();

    public RecommendationRun(int studentId, String strategy, List<RecommendationResult> results) {
        this.studentId = studentId;
        this.strategy = strategy;
        this.results = results == null ? new ArrayList<>() : results;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }

    public RunStatus getStatus() { return status; }
    public void setStatus(RunStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<RecommendationResult> getResults() { return results; }
    public void setResults(List<RecommendationResult> results) {
        this.results = results == null ? new ArrayList<>() : results;
    }
}

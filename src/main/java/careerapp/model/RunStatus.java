package careerapp.model;

/**
 * Lifecycle of a recommendation run, as in the state machine diagram:
 * <ul>
 *   <li>CURRENT  - the latest run, matching the student's profile</li>
 *   <li>OUTDATED - the profile or a scored career changed after the run</li>
 *   <li>ARCHIVED - a newer run has been saved; kept for history</li>
 * </ul>
 */
public enum RunStatus {
    CURRENT,
    OUTDATED,
    ARCHIVED
}

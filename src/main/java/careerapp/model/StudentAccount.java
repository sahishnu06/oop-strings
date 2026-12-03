package careerapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A student user. The profile and shortlist are loaded separately
 * (ProfileDAO / ShortlistDAO) and attached when needed.
 */
public class StudentAccount extends UserAccount {

    private StudentProfile profile;                       // may be null until created
    private List<CareerProfile> shortlist = new ArrayList<>();

    public StudentAccount(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash);
    }

    public StudentAccount(String name, String email, String passwordHash) {
        this(0, name, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    public StudentProfile getProfile() { return profile; }
    public void setProfile(StudentProfile profile) { this.profile = profile; }

    public List<CareerProfile> getShortlist() { return shortlist; }
    public void setShortlist(List<CareerProfile> shortlist) {
        this.shortlist = shortlist == null ? new ArrayList<>() : shortlist;
    }
}

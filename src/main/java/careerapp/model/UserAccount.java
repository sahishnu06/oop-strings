package careerapp.model;

import java.time.LocalDateTime;

/**
 * Base class for every account (abstract UserAccount in the class diagram).
 * Subclasses decide their own {@link Role}, which is how the app knows
 * which dashboard to open after login (polymorphism).
 */
public abstract class UserAccount {

    private int id;                 // 0 until saved to the database
    private String name;
    private String email;
    private String passwordHash;    // never the plain password
    private LocalDateTime createdAt;

    protected UserAccount(int id, String name, String email, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    /** Each subclass says which role it is. */
    public abstract Role getRole();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return name + " <" + email + "> (" + getRole() + ")";
    }
}

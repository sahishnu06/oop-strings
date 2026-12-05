package com.careerapp.model;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Abstract account holder. Students and Career Advisers share identity and
 * authentication data but differ in what they are allowed to do, which each
 * subclass defines by overriding {@link #getPermissions()} (polymorphism).
 */
public abstract class User extends Entity {
    private String fullName;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt = LocalDateTime.now();

    protected User(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    /** @return the role of this account; fixed by the concrete subclass */
    public abstract Role getRole();

    /** @return the set of actions this kind of user may perform */
    public abstract Set<Permission> getPermissions();

    /** @return a short welcome line shown at the top of the user's dashboard */
    public abstract String getWelcomeMessage();

    public boolean hasPermission(Permission permission) {
        return getPermissions().contains(permission);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return fullName + " <" + email + ">";
    }
}

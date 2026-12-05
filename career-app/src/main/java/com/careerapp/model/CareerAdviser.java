package com.careerapp.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** A career adviser who maintains career profiles, skills and learning resources. */
public class CareerAdviser extends User {
    private static final Set<Permission> PERMISSIONS = Collections.unmodifiableSet(EnumSet.of(
            Permission.BROWSE_CAREERS, Permission.MANAGE_CAREERS, Permission.MANAGE_SKILLS,
            Permission.MANAGE_RESOURCES, Permission.VIEW_ALL_RECOMMENDATIONS));

    private String department = "Careers Service";

    public CareerAdviser(String fullName, String email) {
        super(fullName, email);
    }

    @Override
    public Role getRole() {
        return Role.CAREER_ADVISER;
    }

    @Override
    public Set<Permission> getPermissions() {
        return PERMISSIONS;
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + " (" + department + "). Manage careers, skills and resources.";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department == null || department.isBlank() ? "Careers Service" : department.trim();
    }
}

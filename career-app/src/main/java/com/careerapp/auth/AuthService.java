package com.careerapp.auth;

import com.careerapp.exception.AuthenticationException;
import com.careerapp.exception.ValidationException;
import com.careerapp.model.CareerAdviser;
import com.careerapp.model.Role;
import com.careerapp.model.Student;
import com.careerapp.model.User;
import com.careerapp.util.Validator;

import java.util.Objects;

/**
 * Account management and authentication: register, log in, log out, update
 * details, change password and delete an account. All input is validated here,
 * so the GUI only has to catch the exceptions and show their messages.
 */
public class AuthService {
    /** One message for both an unknown email and a wrong password, so nobody can probe which emails exist. */
    static final String LOGIN_FAILED = "Incorrect email or password.";

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = Objects.requireNonNull(users, "users");
    }

    /**
     * Creates a new account. The concrete class (Student or CareerAdviser) is
     * chosen from the role, so the rest of the system receives the right type.
     */
    public User register(String fullName, String email, String password, String confirmPassword, Role role)
            throws ValidationException {
        String name = Validator.validateName(fullName);
        String normalisedEmail = Validator.validateEmail(email);
        Validator.validatePassword(password);
        Validator.validatePasswordConfirmation(password, confirmPassword);
        if (role == null) {
            throw new ValidationException("Please choose a role.");
        }
        if (users.findByEmail(normalisedEmail).isPresent()) {
            throw new ValidationException("An account with this email already exists.");
        }
        User user = createUser(role, name, normalisedEmail);
        user.setPasswordHash(PasswordHasher.hash(password));
        return users.create(user);
    }

    /** Factory method: maps a role to the matching User subclass. */
    public static User createUser(Role role, String name, String email) {
        return switch (role) {
            case STUDENT -> new Student(name, email);
            case CAREER_ADVISER -> new CareerAdviser(name, email);
        };
    }

    /** Checks the credentials and, if they are correct, starts the session. */
    public User login(String email, String password) throws AuthenticationException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter your email and password.");
        }
        User user = users.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new AuthenticationException(LOGIN_FAILED));
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException(LOGIN_FAILED);
        }
        Session.start(user);
        return user;
    }

    public void logout() {
        Session.end();
    }

    /** Updates a user's name and email. */
    public void updateDetails(User user, String fullName, String email) throws ValidationException {
        String name = Validator.validateName(fullName);
        String normalisedEmail = Validator.validateEmail(email);
        boolean takenByAnother = users.findByEmail(normalisedEmail)
                .filter(other -> other.getId() != user.getId())
                .isPresent();
        if (takenByAnother) {
            throw new ValidationException("Another account already uses this email.");
        }
        user.setFullName(name);
        user.setEmail(normalisedEmail);
        users.update(user);
    }

    /** Changes the password after confirming the current one. */
    public void changePassword(User user, String currentPassword, String newPassword, String confirmPassword)
            throws AuthenticationException, ValidationException {
        if (!PasswordHasher.verify(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Your current password is incorrect.");
        }
        Validator.validatePassword(newPassword);
        Validator.validatePasswordConfirmation(newPassword, confirmPassword);
        if (newPassword.equals(currentPassword)) {
            throw new ValidationException("The new password must be different from the current one.");
        }
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        users.update(user);
    }

    /** Deletes the account once the user re-enters their password, then ends the session. */
    public void deleteAccount(User user, String password) throws AuthenticationException {
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException("Password is incorrect, so the account was not deleted.");
        }
        users.delete(user.getId());
        Session.end();
    }
}

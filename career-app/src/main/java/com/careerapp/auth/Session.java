package com.careerapp.auth;

import com.careerapp.exception.AuthorizationException;
import com.careerapp.model.Permission;
import com.careerapp.model.User;

import java.util.Optional;

/**
 * Holds the user who is signed in to the running application.
 * Services and screens call {@link #require(Permission)} before a protected
 * action, which is how role-based access is enforced.
 */
public final class Session {
    private static User currentUser;

    private Session() {
        // static holder: not instantiable
    }

    /** Only AuthService starts a session, after checking the password. */
    static void start(User user) {
        currentUser = user;
    }

    public static void end() {
        currentUser = null;
    }

    public static Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    public static boolean isSignedIn() {
        return currentUser != null;
    }

    /**
     * @return the signed-in user, provided their role holds the permission
     * @throws AuthorizationException when nobody is signed in or the role lacks the permission
     */
    public static User require(Permission permission) throws AuthorizationException {
        if (currentUser == null) {
            throw new AuthorizationException("Please log in first.");
        }
        if (!currentUser.hasPermission(permission)) {
            throw new AuthorizationException("Your role (" + currentUser.getRole() + ") is not allowed to do this.");
        }
        return currentUser;
    }
}

package com.careerapp.auth;

import com.careerapp.model.User;

import java.util.List;
import java.util.Optional;

/**
 * The storage contract that the authentication layer needs.
 *
 * The database part of the project implements this interface with JDBC (for
 * example {@code UserDao implements UserRepository}), and
 * {@link InMemoryUserRepository} implements it for unit tests. AuthService only
 * depends on this abstraction, so it works unchanged with either.
 *
 * Implementations must return a {@link com.careerapp.model.Student} or a
 * {@link com.careerapp.model.CareerAdviser} according to the stored role.
 */
public interface UserRepository {

    Optional<User> findById(int id);

    /** Email look-ups are case-insensitive; callers pass the email already lower-cased. */
    Optional<User> findByEmail(String email);

    List<User> findAll();

    /** Inserts a new user, sets its generated id, and returns it. */
    User create(User user);

    /** Saves changes to the name, email and password hash of an existing user. */
    void update(User user);

    void delete(int id);
}

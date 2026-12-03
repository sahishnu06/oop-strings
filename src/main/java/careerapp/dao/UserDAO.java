package careerapp.dao;

import careerapp.db.DatabaseManager;
import careerapp.model.CareerAdviserAccount;
import careerapp.model.Role;
import careerapp.model.StudentAccount;
import careerapp.model.UserAccount;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Stores user accounts. Returns a {@link StudentAccount} or a
 * {@link CareerAdviserAccount} depending on the role column, so callers get
 * the right subclass without checking the role themselves.
 *
 * <p>This class only stores the password hash it is given. Hashing and
 * checking passwords is the authentication code's job.</p>
 */
public class UserDAO extends BaseDao implements CrudDao<UserAccount> {

    private static final String SELECT_USER =
            "SELECT user_id, name, email, password_hash, role, created_at FROM users ";

    public UserDAO(DatabaseManager db) {
        super(db);
    }

    /**
     * @throws careerapp.db.DuplicateEntryException if the email is already registered
     */
    @Override
    public int create(UserAccount user) {
        Objects.requireNonNull(user, "user");
        int id = inTransaction("Could not create account", c ->
                insertAndGetId(c,
                        "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)",
                        user.getName().trim(), user.getEmail().trim(), user.getPasswordHash(),
                        user.getRole().name()));
        user.setId(id);
        return id;
    }

    @Override
    public Optional<UserAccount> findById(int id) {
        return queryOne(SELECT_USER + "WHERE user_id = ?", this::mapUser, id);
    }

    /** Used at login. Email matching ignores upper/lower case. */
    public Optional<UserAccount> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return queryOne(SELECT_USER + "WHERE email = ?", this::mapUser, email.trim());
    }

    public boolean emailExists(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public List<UserAccount> findAll() {
        return queryList(SELECT_USER + "ORDER BY name", this::mapUser);
    }

    public List<UserAccount> findByRole(Role role) {
        return queryList(SELECT_USER + "WHERE role = ? ORDER BY name", this::mapUser, role.name());
    }

    /**
     * Saves name, email and password hash. The role can't be changed.
     * @throws careerapp.db.DuplicateEntryException if the new email belongs to someone else
     */
    @Override
    public boolean update(UserAccount user) {
        Objects.requireNonNull(user, "user");
        return executeUpdate(
                "UPDATE users SET name = ?, email = ?, password_hash = ? WHERE user_id = ?",
                user.getName().trim(), user.getEmail().trim(), user.getPasswordHash(), user.getId()) == 1;
    }

    /** Deletes the account and, through ON DELETE CASCADE, its profile, shortlist and history. */
    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM users WHERE user_id = ?", id) == 1;
    }

    private UserAccount mapUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String hash = rs.getString("password_hash");
        Role role = Role.valueOf(rs.getString("role"));

        UserAccount user = switch (role) {
            case STUDENT -> new StudentAccount(id, name, email, hash);
            case ADVISER -> new CareerAdviserAccount(id, name, email, hash);
        };
        user.setCreatedAt(parseTimestamp(rs.getString("created_at")));
        return user;
    }
}

package careerapp.dao;

import careerapp.db.DataAccessException;
import careerapp.db.DatabaseManager;
import careerapp.db.DuplicateEntryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Shared plumbing for every DAO: running queries with parameters, turning
 * rows into objects, transactions, and converting SQL errors into
 * {@link DataAccessException}. Subclasses only write the SQL and the mapping.
 *
 * <p>All SQL uses {@code ?} placeholders (PreparedStatement), never string
 * concatenation of user input, which prevents SQL injection.</p>
 */
public abstract class BaseDao {

    /** Turns the current row of a ResultSet into an object. */
    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** A block of database work that runs inside one transaction. */
    @FunctionalInterface
    protected interface TransactionWork<R> {
        R run(Connection connection) throws SQLException;
    }

    private static final DateTimeFormatter SQLITE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    protected final DatabaseManager db;

    protected BaseDao(DatabaseManager db) {
        this.db = Objects.requireNonNull(db, "DatabaseManager must not be null");
    }

    // ------------------------------------------------------------------
    // Versions that open and close their own connection
    // ------------------------------------------------------------------

    protected <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = db.getConnection()) {
            return queryList(c, sql, mapper, params);
        } catch (SQLException e) {
            throw translate("Query failed", e);
        }
    }

    protected <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = queryList(sql, mapper, params);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /** Runs an INSERT/UPDATE/DELETE and returns how many rows changed. */
    protected int executeUpdate(String sql, Object... params) {
        try (Connection c = db.getConnection()) {
            return executeUpdate(c, sql, params);
        } catch (SQLException e) {
            throw translate("Update failed", e);
        }
    }

    /**
     * Runs several statements as one unit: either all of them are saved or,
     * if anything fails, none are (rollback).
     */
    protected <R> R inTransaction(String errorMessage, TransactionWork<R> work) {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                R result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw translate(errorMessage, e);
        }
    }

    // ------------------------------------------------------------------
    // Versions that use a connection the caller already has (for transactions)
    // ------------------------------------------------------------------

    protected static <T> List<T> queryList(Connection c, String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        }
    }

    protected static int executeUpdate(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /** Runs an INSERT and returns the id the database generated for the new row. */
    protected static int insertAndGetId(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Insert did not return a generated id");
    }

    /**
     * Returns the id of a name in a simple lookup table (qualifications,
     * interests), inserting it first if it is new. This is what keeps each
     * name stored once (3NF) while the GUI can still work with plain strings.
     */
    protected static int findOrCreateLookupId(Connection c, String table, String idColumn, String name)
            throws SQLException {
        // Table/column names come from our own code, never from user input.
        String clean = name.trim();
        executeUpdate(c, "INSERT OR IGNORE INTO " + table + " (name) VALUES (?)", clean);
        List<Integer> ids = queryList(c,
                "SELECT " + idColumn + " FROM " + table + " WHERE name = ?",
                rs -> rs.getInt(1), clean);
        return ids.get(0);
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    /** Builds "?, ?, ?" for an IN (...) clause with n values. */
    protected static String placeholders(int n) {
        return String.join(", ", java.util.Collections.nCopies(n, "?"));
    }

    /** Removes blanks and duplicates (case-insensitive) from a list of names, keeping order. */
    protected static List<String> cleanNames(Collection<String> names) {
        List<String> result = new ArrayList<>();
        if (names == null) return result;
        for (String n : names) {
            if (n == null || n.isBlank()) continue;
            String t = n.trim();
            if (result.stream().noneMatch(existing -> existing.equalsIgnoreCase(t))) {
                result.add(t);
            }
        }
        return result;
    }

    /** SQLite stores CURRENT_TIMESTAMP as UTC text; convert it to local time. */
    protected static LocalDateTime parseTimestamp(String value) {
        if (value == null) return null;
        try {
            return LocalDateTime.parse(value, SQLITE_TIMESTAMP)
                    .atOffset(ZoneOffset.UTC)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Wraps a SQLException, using a more specific type for duplicate values. */
    protected static DataAccessException translate(String message, SQLException e) {
        String detail = e.getMessage() == null ? "" : e.getMessage();
        if (detail.contains("UNIQUE constraint failed")) {
            return new DuplicateEntryException(message + ": that value already exists", e);
        }
        return new DataAccessException(message + ": " + detail, e);
    }
}

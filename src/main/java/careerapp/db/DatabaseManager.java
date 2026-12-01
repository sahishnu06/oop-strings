package careerapp.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Owns the connection to the SQLite database file and creates the tables
 * the first time the application runs.
 *
 * <p>Usage, once at start-up (e.g. in Main):</p>
 * <pre>
 *     DatabaseManager db = new DatabaseManager("career_app.db");
 *     db.initialise();               // creates tables + starter data if needed
 *     UserDAO users = new UserDAO(db);
 * </pre>
 *
 * <p>Every DAO asks this class for a fresh {@link Connection} and closes it
 * when it is done (try-with-resources), so no connection is ever left open.</p>
 */
public class DatabaseManager {

    /** Default database file, created in the folder the app is run from. */
    public static final String DEFAULT_DB_FILE = "career_app.db";

    private static final String SCHEMA_RESOURCE = "/db/schema.sql";
    private static final String SEED_RESOURCE = "/db/seed.sql";

    private final String jdbcUrl;

    /** Uses {@value #DEFAULT_DB_FILE} in the current working directory. */
    public DatabaseManager() {
        this(DEFAULT_DB_FILE);
    }

    /**
     * @param dbFilePath path to the SQLite file; it is created if it does not exist
     */
    public DatabaseManager(String dbFilePath) {
        if (dbFilePath == null || dbFilePath.isBlank()) {
            throw new IllegalArgumentException("Database file path must not be empty");
        }
        this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
    }

    /**
     * Opens a new connection with foreign keys switched on.
     * SQLite ignores foreign keys unless this pragma is set on every connection,
     * so all connections must come from here.
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    /**
     * Creates any missing tables, then loads the starter data if the
     * database has no careers yet. Safe to call every time the app starts.
     *
     * @throws DataAccessException if the scripts cannot be read or run
     */
    public void initialise() {
        try (Connection connection = getConnection()) {
            runScript(connection, SCHEMA_RESOURCE);
            if (isEmpty(connection)) {
                runScript(connection, SEED_RESOURCE);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not initialise the database", e);
        }
    }

    private boolean isEmpty(Connection connection) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM careers")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    /** Runs every statement in a .sql file on the classpath inside one transaction. */
    private void runScript(Connection connection, String resourcePath) throws SQLException {
        List<String> statements = splitStatements(readResource(resourcePath));
        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (Statement st = connection.createStatement()) {
            for (String sql : statements) {
                st.execute(sql);
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    private String readResource(String resourcePath) {
        try (InputStream in = DatabaseManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new DataAccessException("Missing resource on classpath: " + resourcePath, null);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Could not read " + resourcePath, e);
        }
    }

    /**
     * Splits a script on semicolons, ignoring "--" comments and semicolons
     * inside quoted strings. Enough for our own schema/seed files.
     */
    static List<String> splitStatements(String script) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;

        for (String line : script.split("\\R")) {
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (!inString && c == '-' && i + 1 < line.length() && line.charAt(i + 1) == '-') {
                    break; // rest of the line is a comment
                }
                if (c == '\'') {
                    inString = !inString;
                }
                if (c == ';' && !inString) {
                    addIfNotBlank(result, current);
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
            current.append('\n');
        }
        addIfNotBlank(result, current);
        return result;
    }

    private static void addIfNotBlank(List<String> list, StringBuilder sb) {
        String sql = sb.toString().trim();
        if (!sql.isEmpty()) {
            list.add(sql);
        }
    }
}

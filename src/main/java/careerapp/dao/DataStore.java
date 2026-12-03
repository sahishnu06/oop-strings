package careerapp.dao;

import careerapp.db.DatabaseManager;

/**
 * One place to get every DAO, so the rest of the app only creates this once:
 *
 * <pre>
 *     DataStore data = DataStore.open("career_app.db");
 *     data.users().findByEmail(email);
 *     data.careers().getCareers();
 * </pre>
 *
 * Pass this into the services/controllers instead of creating DAOs everywhere.
 */
public class DataStore {

    private final DatabaseManager db;
    private final UserDAO users;
    private final SkillDAO skills;
    private final CareerDAO careers;
    private final ProfileDAO profiles;
    private final ResourceDAO resources;
    private final ShortlistDAO shortlist;
    private final RecommendationDAO recommendations;

    public DataStore(DatabaseManager db) {
        this.db = db;
        this.users = new UserDAO(db);
        this.skills = new SkillDAO(db);
        this.careers = new CareerDAO(db);
        this.profiles = new ProfileDAO(db);
        this.resources = new ResourceDAO(db);
        this.shortlist = new ShortlistDAO(db);
        this.recommendations = new RecommendationDAO(db);
    }

    /** Opens (or creates) the database file, builds the tables and loads starter data if empty. */
    public static DataStore open(String dbFilePath) {
        DatabaseManager db = new DatabaseManager(dbFilePath);
        db.initialise();
        return new DataStore(db);
    }

    /** Same as {@link #open(String)} using career_app.db in the working folder. */
    public static DataStore open() {
        return open(DatabaseManager.DEFAULT_DB_FILE);
    }

    public DatabaseManager database() { return db; }
    public UserDAO users() { return users; }
    public SkillDAO skills() { return skills; }
    public CareerDAO careers() { return careers; }
    public ProfileDAO profiles() { return profiles; }
    public ResourceDAO resources() { return resources; }
    public ShortlistDAO shortlist() { return shortlist; }
    public RecommendationDAO recommendations() { return recommendations; }
}

package careerapp.dao;

import careerapp.db.DatabaseManager;
import org.junit.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DatabaseSetupTest extends DaoTestBase {

    @Test
    public void starterDataIsLoaded() {
        assertEquals(9, data.careers().getCareers().size());
        assertEquals(16, data.skills().findAll().size());
        assertEquals(15, data.resources().findAll().size());
    }

    @Test
    public void initialisingTwiceDoesNotDuplicateData() {
        data.database().initialise();
        data.database().initialise();
        assertEquals(9, data.careers().getCareers().size());
    }

    @Test
    public void foreignKeysAreSwitchedOn() throws Exception {
        try (Connection c = data.database().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyPathIsRejected() {
        new DatabaseManager(" ");
    }
}

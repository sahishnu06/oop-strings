package careerapp.dao;

import careerapp.model.CareerAdviserAccount;
import careerapp.model.StudentAccount;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Gives every test a brand-new database file with the starter data loaded,
 * and deletes it afterwards, so tests never affect each other.
 */
public abstract class DaoTestBase {

    protected File dbFile;
    protected DataStore data;

    @Before
    public void openFreshDatabase() throws IOException {
        dbFile = Files.createTempFile("career-test-", ".db").toFile();
        data = DataStore.open(dbFile.getAbsolutePath());
    }

    @After
    public void deleteDatabase() {
        if (dbFile != null) {
            dbFile.delete();
        }
    }

    protected StudentAccount newStudent(String name, String email) {
        StudentAccount s = new StudentAccount(name, email, "test-hash");
        data.users().create(s);
        return s;
    }

    protected CareerAdviserAccount newAdviser(String name, String email) {
        CareerAdviserAccount a = new CareerAdviserAccount(name, email, "test-hash");
        data.users().create(a);
        return a;
    }
}

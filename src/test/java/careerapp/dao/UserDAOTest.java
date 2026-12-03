package careerapp.dao;

import careerapp.db.DuplicateEntryException;
import careerapp.model.CareerAdviserAccount;
import careerapp.model.Role;
import careerapp.model.StudentAccount;
import careerapp.model.StudentProfile;
import careerapp.model.UserAccount;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UserDAOTest extends DaoTestBase {

    @Test
    public void createSetsIdAndReturnsRightSubclass() {
        StudentAccount s = newStudent("Test Student", "student@test.ac.uk");
        CareerAdviserAccount a = newAdviser("Test Adviser", "adviser@test.ac.uk");

        assertTrue(s.getId() > 0);
        UserAccount loadedS = data.users().findById(s.getId()).orElseThrow();
        UserAccount loadedA = data.users().findById(a.getId()).orElseThrow();

        assertTrue(loadedS instanceof StudentAccount);
        assertTrue(loadedA instanceof CareerAdviserAccount);
        assertEquals(Role.ADVISER, loadedA.getRole());
        assertEquals("test-hash", loadedS.getPasswordHash());
    }

    @Test
    public void emailLookupIgnoresCase() {
        newStudent("Test Student", "student@test.ac.uk");
        assertTrue(data.users().findByEmail("STUDENT@Test.ac.uk").isPresent());
        assertTrue(data.users().emailExists("student@test.ac.uk"));
        assertFalse(data.users().emailExists("nobody@test.ac.uk"));
    }

    @Test(expected = DuplicateEntryException.class)
    public void duplicateEmailIsRejected() {
        newStudent("One", "same@test.ac.uk");
        newStudent("Two", "SAME@test.ac.uk");
    }

    @Test
    public void updateChangesDetails() {
        StudentAccount s = newStudent("Old Name", "old@test.ac.uk");
        s.setName("New Name");
        s.setEmail("new@test.ac.uk");
        assertTrue(data.users().update(s));
        assertEquals("New Name", data.users().findByEmail("new@test.ac.uk").orElseThrow().getName());
    }

    @Test
    public void deleteRemovesProfileToo() {
        StudentAccount s = newStudent("Gone", "gone@test.ac.uk");
        data.profiles().saveProfile(new StudentProfile(s.getId()));
        assertTrue(data.users().delete(s.getId()));
        assertFalse(data.users().findById(s.getId()).isPresent());
        assertFalse(data.profiles().hasProfile(s.getId()));
    }

    @Test
    public void findByRoleFilters() {
        newStudent("S", "s@test.ac.uk");
        newAdviser("A", "a@test.ac.uk");
        assertEquals(1, data.users().findByRole(Role.STUDENT).size());
        assertEquals(1, data.users().findByRole(Role.ADVISER).size());
    }
}

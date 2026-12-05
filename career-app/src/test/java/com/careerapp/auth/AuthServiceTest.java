package com.careerapp.auth;

import com.careerapp.exception.AuthenticationException;
import com.careerapp.exception.AuthorizationException;
import com.careerapp.exception.ValidationException;
import com.careerapp.model.CareerAdviser;
import com.careerapp.model.Permission;
import com.careerapp.model.Role;
import com.careerapp.model.Student;
import com.careerapp.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private InMemoryUserRepository repo;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        repo = new InMemoryUserRepository();
        auth = new AuthService(repo);
    }

    @AfterEach
    void tearDown() {
        Session.end();
    }

    @Test
    void registerCreatesSubclassMatchingRole() throws Exception {
        User s = auth.register("Alex Smith", "Alex@Example.com", "secret123", "secret123", Role.STUDENT);
        User a = auth.register("Dana Jones", "dana@example.com", "secret123", "secret123", Role.CAREER_ADVISER);
        assertInstanceOf(Student.class, s);
        assertInstanceOf(CareerAdviser.class, a);
        assertEquals("alex@example.com", s.getEmail(), "email is normalised to lower case");
        assertNotEquals("secret123", s.getPasswordHash(), "password is never stored in plain text");
    }

    @Test
    void registerRejectsDuplicateEmailIgnoringCase() throws Exception {
        auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("Other", "ALEX@example.com", "secret123", "secret123", Role.STUDENT));
        assertTrue(e.getMessage().contains("already exists"));
    }

    @Test
    void registerRejectsMismatchedPasswordsAndMissingRole() {
        assertThrows(ValidationException.class,
                () -> auth.register("Alex", "alex@example.com", "secret123", "secret124", Role.STUDENT));
        assertThrows(ValidationException.class,
                () -> auth.register("Alex", "alex@example.com", "secret123", "secret123", null));
    }

    @Test
    void loginStartsSessionAndLogoutEndsIt() throws Exception {
        auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        User u = auth.login("  ALEX@example.com ", "secret123");
        assertTrue(Session.isSignedIn());
        assertSame(u, Session.currentUser().orElseThrow());
        auth.logout();
        assertFalse(Session.isSignedIn());
    }

    @Test
    void loginFailsWithSameMessageForWrongPasswordAndUnknownEmail() throws Exception {
        auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        AuthenticationException wrongPw = assertThrows(AuthenticationException.class,
                () -> auth.login("alex@example.com", "wrongpass1"));
        AuthenticationException unknown = assertThrows(AuthenticationException.class,
                () -> auth.login("nobody@example.com", "secret123"));
        assertEquals(wrongPw.getMessage(), unknown.getMessage());
        assertFalse(Session.isSignedIn());
    }

    @Test
    void roleBasedAccessIsEnforced() throws Exception {
        auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        assertThrows(AuthorizationException.class, () -> Session.require(Permission.BROWSE_CAREERS),
                "nobody signed in yet");
        auth.login("alex@example.com", "secret123");
        assertDoesNotThrow(() -> Session.require(Permission.GENERATE_RECOMMENDATIONS));
        assertThrows(AuthorizationException.class, () -> Session.require(Permission.MANAGE_CAREERS));
    }

    @Test
    void updateDetailsRejectsEmailUsedByAnotherAccount() throws Exception {
        User alex = auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        auth.register("Sam Lee", "sam@example.com", "secret123", "secret123", Role.STUDENT);
        assertThrows(ValidationException.class, () -> auth.updateDetails(alex, "Alex Smith", "sam@example.com"));
        auth.updateDetails(alex, "Alex B. Smith", "alex@example.com");
        assertEquals("Alex B. Smith", repo.findById(alex.getId()).orElseThrow().getFullName());
    }

    @Test
    void changePasswordRequiresCurrentPassword() throws Exception {
        User alex = auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        assertThrows(AuthenticationException.class,
                () -> auth.changePassword(alex, "wrong1234", "newpass99", "newpass99"));
        auth.changePassword(alex, "secret123", "newpass99", "newpass99");
        assertDoesNotThrow(() -> auth.login("alex@example.com", "newpass99"));
        assertThrows(AuthenticationException.class, () -> auth.login("alex@example.com", "secret123"));
    }

    @Test
    void deleteAccountRemovesUserAndEndsSession() throws Exception {
        User alex = auth.register("Alex Smith", "alex@example.com", "secret123", "secret123", Role.STUDENT);
        auth.login("alex@example.com", "secret123");
        assertThrows(AuthenticationException.class, () -> auth.deleteAccount(alex, "nope12345"));
        auth.deleteAccount(alex, "secret123");
        assertTrue(repo.findById(alex.getId()).isEmpty());
        assertFalse(Session.isSignedIn());
    }
}

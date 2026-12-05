package com.careerapp.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void verifiesCorrectPasswordOnly() {
        String stored = PasswordHasher.hash("secret123");
        assertTrue(PasswordHasher.verify("secret123", stored));
        assertFalse(PasswordHasher.verify("secret124", stored));
    }

    @Test
    void sameInputGivesDifferentHashesBecauseOfSalt() {
        assertNotEquals(PasswordHasher.hash("secret123"), PasswordHasher.hash("secret123"));
    }

    @Test
    void corruptOrMissingHashNeverVerifies() {
        assertFalse(PasswordHasher.verify("secret123", "not-a-hash"));
        assertFalse(PasswordHasher.verify("secret123", "1:%%%:%%%"));
        assertFalse(PasswordHasher.verify("secret123", null));
        assertFalse(PasswordHasher.verify(null, PasswordHasher.hash("x1234567")));
    }
}

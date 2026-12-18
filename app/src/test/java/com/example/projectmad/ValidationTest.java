package com.example.projectmad;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationTest {

    @Test
    public void acceptsIndonesianMobileNumbers() {
        assertTrue(Validation.isValidPhone("081234567890"));
        assertTrue(Validation.isValidPhone("+6281234567890"));
        assertTrue(Validation.isValidPhone("0812-3456-789"));
    }

    @Test
    public void rejectsBadNumbers() {
        assertFalse(Validation.isValidPhone("12345"));
        assertFalse(Validation.isValidPhone("0712345678"));
        assertFalse(Validation.isValidPhone("08abc4567890"));
        assertFalse(Validation.isValidPhone("08123456789012345"));
    }

    @Test
    public void nameNeedsThreeCharacters() {
        assertTrue(Validation.isValidName("Ana"));
        assertFalse(Validation.isValidName("  A "));
    }
}

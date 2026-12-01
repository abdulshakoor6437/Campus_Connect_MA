package com.example.campusconnect;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for ValidationUtils logic.
 */
public class ValidationUtilsTest {

    @Test
    public void testIsValidPassword() {
        assertTrue(ValidationUtils.isValidPassword("Password@123"));
        assertTrue(ValidationUtils.isValidPassword("123456"));
        assertFalse(ValidationUtils.isValidPassword("12345"));
        assertFalse(ValidationUtils.isValidPassword(""));
        assertFalse(ValidationUtils.isValidPassword(null));
    }

    @Test
    public void testPasswordsMatch() {
        assertTrue(ValidationUtils.passwordsMatch("Password@123", "Password@123"));
        assertFalse(ValidationUtils.passwordsMatch("Password@123", "password@123"));
        assertFalse(ValidationUtils.passwordsMatch("Password@123", "DifferentPassword"));
        assertFalse(ValidationUtils.passwordsMatch(null, "Password@123"));
        assertFalse(ValidationUtils.passwordsMatch("Password@123", null));
    }

    @Test
    public void testCheckCredentials() {
        assertTrue(ValidationUtils.checkCredentials("user@example.com", "Password@123"));
        // Case-insensitive email check
        assertTrue(ValidationUtils.checkCredentials("USER@EXAMPLE.COM", "Password@123"));
        assertTrue(ValidationUtils.checkCredentials("  user@example.com  ", "Password@123"));

        // Invalid credentials
        assertFalse(ValidationUtils.checkCredentials("user@example.com", "WrongPassword"));
        assertFalse(ValidationUtils.checkCredentials("wrong@example.com", "Password@123"));
        assertFalse(ValidationUtils.checkCredentials(null, "Password@123"));
        assertFalse(ValidationUtils.checkCredentials("user@example.com", null));
    }

    @Test
    public void testIsNotEmpty() {
        assertTrue(ValidationUtils.isNotEmpty("John"));
        assertFalse(ValidationUtils.isNotEmpty(""));
        assertFalse(ValidationUtils.isNotEmpty("   "));
        assertFalse(ValidationUtils.isNotEmpty(null));
    }

    @Test
    public void testIsValidCreditHoursInt() {
        assertTrue(ValidationUtils.isValidCreditHours(1));
        assertTrue(ValidationUtils.isValidCreditHours(3));
        assertTrue(ValidationUtils.isValidCreditHours(6));
        assertFalse(ValidationUtils.isValidCreditHours(0));
        assertFalse(ValidationUtils.isValidCreditHours(-2));
        assertFalse(ValidationUtils.isValidCreditHours(7));
    }

    @Test
    public void testIsValidCreditHoursString() {
        assertTrue(ValidationUtils.isValidCreditHours("1"));
        assertTrue(ValidationUtils.isValidCreditHours(" 4 "));
        assertTrue(ValidationUtils.isValidCreditHours("6"));
        assertFalse(ValidationUtils.isValidCreditHours("0"));
        assertFalse(ValidationUtils.isValidCreditHours("7"));
        assertFalse(ValidationUtils.isValidCreditHours("abc"));
        assertFalse(ValidationUtils.isValidCreditHours(""));
        assertFalse(ValidationUtils.isValidCreditHours((String) null));
    }

    @Test
    public void testParseCreditHours() {
        assertEquals(3, ValidationUtils.parseCreditHours("3"));
        assertEquals(6, ValidationUtils.parseCreditHours(" 6 "));
        assertEquals(-1, ValidationUtils.parseCreditHours("0"));
        assertEquals(-1, ValidationUtils.parseCreditHours("8"));
        assertEquals(-1, ValidationUtils.parseCreditHours("xyz"));
        assertEquals(-1, ValidationUtils.parseCreditHours(null));
    }
}

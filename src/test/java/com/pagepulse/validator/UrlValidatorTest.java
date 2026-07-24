package com.pagepulse.validator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UrlValidatorTest {

    private final UrlValidator validator = new UrlValidator();

    @Test
    void testValidUrls() {
        assertTrue(validator.isValid("https://openai.com", null));
        assertTrue(validator.isValid("http://example.com", null));
        assertTrue(validator.isValid("https://www.google.com/path?query=1", null));
    }

    @Test
    void testInvalidUrls() {
        assertFalse(validator.isValid(null, null));
        assertFalse(validator.isValid("", null));
        assertFalse(validator.isValid("ftp://example.com", null));
        assertFalse(validator.isValid("file:///etc/passwd", null));
        assertFalse(validator.isValid("localhost", null));
        assertFalse(validator.isValid("http://localhost", null));
        assertFalse(validator.isValid("http://localhost:8080", null));
        assertFalse(validator.isValid("http://127.0.0.1", null));
        assertFalse(validator.isValid("http://192.168.1.1", null));
        assertFalse(validator.isValid("http://10.0.0.1", null));
        assertFalse(validator.isValid("http://172.16.0.1", null));
        assertFalse(validator.isValid("invalid_url", null));
    }
}

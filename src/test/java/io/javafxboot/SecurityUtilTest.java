package io.javafxboot;

import io.javafxboot.exception.BusinessException;
import io.javafxboot.util.SecurityUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityUtilTest {

    @Test
    void matchesValidPassword() {
        String raw = "admin123";
        String encoded = SecurityUtil.encode(raw);
        assertTrue(SecurityUtil.matches(raw, encoded));
    }

    @Test
    void rejectsWrongPassword() {
        String encoded = SecurityUtil.encode("admin123");
        assertFalse(SecurityUtil.matches("wrong", encoded));
    }

    @Test
    void rejectsInvalidHashFormat() {
        assertFalse(SecurityUtil.matches("admin123", "not-a-bcrypt-hash"));
    }
}

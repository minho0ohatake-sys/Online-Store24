package com.devcamp.apionline_store.backend.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneUtilsTest {

    @Test
    void normalizesVietnamesePhone() {
        assertEquals("0901234567", PhoneUtils.normalize("090 123 4567"));
        assertEquals("0901234567", PhoneUtils.normalize("+84 901 234 567"));
        assertEquals("0901234567", PhoneUtils.normalize("84-901-234-567"));
        assertEquals("0901234567", PhoneUtils.normalize("(090) 123.4567"));
    }

    @Test
    void validatesPhone() {
        assertTrue(PhoneUtils.isValid("0901234567"));
        assertTrue(PhoneUtils.isValid("+84901234567"));
        assertFalse(PhoneUtils.isValid("123"));
        assertFalse(PhoneUtils.isValid("090123456"));
        assertFalse(PhoneUtils.isValid(null));
    }
}

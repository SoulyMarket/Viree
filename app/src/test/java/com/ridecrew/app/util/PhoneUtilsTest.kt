package com.ridecrew.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneUtilsTest {
    @Test fun international_number_keeps_digits_only() {
        assertEquals("+212612345678", PhoneUtils.normalize("+212 6 12-34-56-78"))
    }

    @Test fun national_format_drops_leading_zero_and_adds_default_prefix() {
        assertEquals("+212612345678", PhoneUtils.normalize("0612345678"))
    }

    @Test fun double_zero_becomes_plus() {
        assertEquals("+212612345678", PhoneUtils.normalize("00212612345678"))
    }

    @Test fun bare_digits_get_default_prefix() {
        assertEquals("+212612345678", PhoneUtils.normalize("612345678"))
    }

    @Test fun other_country_is_left_alone() {
        assertEquals("+33612345678", PhoneUtils.normalize("+33 6 12 34 56 78"))
    }

    @Test fun empty_input_stays_empty() {
        assertEquals("", PhoneUtils.normalize("   "))
    }

    @Test fun validity() {
        assertTrue(PhoneUtils.isValid("+212612345678"))
        assertFalse(PhoneUtils.isValid("+21"))
        assertFalse(PhoneUtils.isValid("0612345678"))
        assertFalse(PhoneUtils.isValid(""))
    }

    @Test fun same_number_written_differently_hashes_the_same() {
        val a = PhoneUtils.hash(PhoneUtils.normalize("0612345678"))
        val b = PhoneUtils.hash(PhoneUtils.normalize("+212 612 345 678"))
        assertEquals(a, b)
        assertEquals(64, a.length)
        assertNotEquals(a, PhoneUtils.hash("+212612345679"))
    }

    @Test fun phone_vs_username_detection() {
        assertTrue(PhoneUtils.looksLikePhone("+212 612 345 678"))
        assertTrue(PhoneUtils.looksLikePhone("0612345678"))
        assertFalse(PhoneUtils.looksLikePhone("omar_99"))
        assertFalse(PhoneUtils.looksLikePhone("sara"))
    }

    @Test fun username_rules() {
        assertEquals("omar", UsernameRules.normalize("  @Omar "))
        assertTrue(UsernameRules.isValid("omar_99"))
        assertFalse(UsernameRules.isValid("om"))
        assertFalse(UsernameRules.isValid("has space"))
        assertFalse(UsernameRules.isValid("UPPER"))
    }
}

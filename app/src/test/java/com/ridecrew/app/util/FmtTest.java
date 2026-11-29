/*
 * Projet       : RideCrew
 * Fichier      : FmtTest.java
 * Description  : Tests unitaires du formatage : distances, durees et chronometres.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FmtTest {
    @Test
    public void kilometres_use_one_decimal_below_100() {
        assertEquals("62.0 km", Fmt.km(62.0));
        assertEquals("8.5 km", Fmt.km(8.5));
    }

    @Test
    public void kilometres_are_rounded_from_100() {
        assertEquals("142 km", Fmt.km(141.9));
    }

    @Test
    public void durations_read_in_plain_english() {
        assertEquals("45 min", Fmt.duration(45));
        assertEquals("2 h", Fmt.duration(120));
        assertEquals("1 h 35 min", Fmt.duration(95));
    }

    @Test
    public void countdown_clock_is_zero_padded() {
        assertEquals("00:30", Fmt.clock(30));
        assertEquals("10:05", Fmt.clock(605));
    }
}

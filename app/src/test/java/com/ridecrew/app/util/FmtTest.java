/*
 * Projet       : Viree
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
        assertEquals("62,0 km", Fmt.km(62.0));
        assertEquals("8,5 km", Fmt.km(8.5));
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

    private static long at(int daysAhead, int hour, int minute) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(2026, java.util.Calendar.MARCH, 10, 0, 0, 0);
        c.add(java.util.Calendar.DAY_OF_YEAR, daysAhead);
        c.set(java.util.Calendar.HOUR_OF_DAY, hour);
        c.set(java.util.Calendar.MINUTE, minute);
        return c.getTimeInMillis();
    }

    @Test
    public void daysUntil_counts_calendar_days_not_elapsed_hours() {
        long now = at(0, 15, 0);
        assertEquals("plus tard le meme jour", 0, Fmt.daysUntil(at(0, 18, 0), now));
        assertEquals("demain 08:00 vu a 20:00", 1, Fmt.daysUntil(at(1, 8, 0), at(0, 20, 0)));
        assertEquals("apres-demain 07:30 vu a 15:00", 2, Fmt.daysUntil(at(2, 7, 30), now));
        assertEquals("deja passe : jamais negatif", 0, Fmt.daysUntil(at(0, 9, 0), now));
    }

    @Test
    public void countdown_clock_is_zero_padded() {
        assertEquals("00:30", Fmt.clock(30));
        assertEquals("10:05", Fmt.clock(605));
    }
}

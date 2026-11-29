/*
 * Projet       : RideCrew
 * Fichier      : FakeDataTest.java
 * Description  : Tests unitaires des donnees fictives et du modele : sorties, membres, invitations, routes candidates.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.model.RouteOption;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class FakeDataTest {
    @Before
    public void setUp() {
        FakeData.init();
    }

    @Test
    public void seed_contains_an_invitation_and_confirmed_rides() {
        boolean invitation = false;
        for (Ride r : FakeData.rides) invitation |= r.invitation;
        assertTrue(invitation);
        assertFalse(FakeData.contacts.isEmpty());
        assertFalse(FakeData.friends.isEmpty());
    }

    @Test
    public void next_ride_is_never_an_invitation() {
        Ride next = FakeData.nextRide();
        assertNotNull(next);
        assertFalse(next.invitation);
    }

    @Test
    public void members_in_and_pending_are_counted() {
        Ride r = FakeData.rideById(1);
        assertEquals(3, r.countIn());
        assertEquals(1, r.pendingNames().size());
        assertEquals("Omar", r.pendingNames().get(0));
        assertTrue(r.iAmLeader());
    }

    @Test
    public void a_member_who_declined_is_not_in() {
        Member m = new Member("Sara", Member.ROLE_MEMBER, Member.DECLINED, false);
        assertFalse(m.isIn());
    }

    @Test
    public void each_mode_gives_three_routes_with_the_best_first() {
        String[] modes = {FakeData.MODE_FASTEST, FakeData.MODE_MOUNTAIN, FakeData.MODE_EMPTY, FakeData.MODE_CURVY, FakeData.MODE_OFFROAD};
        for (String mode : modes) {
            List<RouteOption> options = FakeData.routeOptions(mode, 60);
            assertEquals(3, options.size());
            assertTrue(options.get(0).best);
            assertFalse(options.get(1).best);
            assertFalse(options.get(2).best);
        }
    }

    @Test
    public void generated_routes_stay_inside_the_map() {
        float[] xy = FakeData.route(0.16f, 2.1f, 3.3f);
        assertEquals(96, xy.length);
        for (float v : xy) assertTrue(v >= 0f && v <= 1f);
    }

    @Test
    public void messages_are_created_on_demand() {
        assertTrue(FakeData.messagesFor(999).isEmpty());
        FakeData.messagesFor(999).add(null);
        assertEquals(1, FakeData.messagesFor(999).size());
    }
}

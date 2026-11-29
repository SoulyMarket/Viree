/*
 * Projet       : RideCrew
 * Fichier      : Ride.java
 * Description  : Modele : une sortie moto (titre, horaire, mode de route, depart, destination, etapes, membres).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

import java.util.ArrayList;
import java.util.List;

/** Une sortie de groupe (« groupe »). */
public class Ride {
    public final int id;
    public String title;
    public long startMillis;
    public String mode;
    public String startName;
    public String destination;
    public String meetingPoint;
    public final List<String> stops = new ArrayList<>();
    public final List<Member> members = new ArrayList<>();
    public double distanceKm;
    public int durationMin;
    public boolean lateJoinAllowed = true;
    /** Vrai tant que l'utilisateur n'a pas repondu a l'invitation. */
    public boolean invitation;
    public String inviter = "";

    public Ride(int id, String title, long startMillis, String mode, String startName, String destination) {
        this.id = id;
        this.title = title;
        this.startMillis = startMillis;
        this.mode = mode;
        this.startName = startName;
        this.destination = destination;
    }

    public int countIn() {
        int n = 0;
        for (Member m : members) if (m.isIn()) n++;
        return n;
    }

    public List<String> pendingNames() {
        List<String> names = new ArrayList<>();
        for (Member m : members) if (Member.INVITED.equals(m.status)) names.add(m.name);
        return names;
    }

    public Member me() {
        for (Member m : members) if (m.me) return m;
        return null;
    }

    public boolean iAmLeader() {
        Member me = me();
        return me != null && Member.ROLE_LEADER.equals(me.role);
    }

    public String memberNames() {
        StringBuilder sb = new StringBuilder();
        for (Member m : members) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(m.me ? "Vous" : m.name);
        }
        return sb.toString();
    }
}

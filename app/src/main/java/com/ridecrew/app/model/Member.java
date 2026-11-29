/*
 * Projet       : RideCrew
 * Fichier      : Member.java
 * Description  : Modele : un membre d'une sortie avec son role (leader, serre-file, membre) et son statut.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Membre d'un groupe de sortie. */
public class Member {
    public static final String ROLE_LEADER = "leader";
    public static final String ROLE_SWEEPER = "sweeper";
    public static final String ROLE_MEMBER = "member";

    public static final String INVITED = "invited";
    public static final String ACCEPTED = "accepted";
    public static final String CONFIRMED = "confirmed";
    public static final String DECLINED = "declined";
    public static final String MISSED = "missed";

    public final String name;
    public String role;
    public String status;
    public final boolean me;

    public Member(String name, String role, String status, boolean me) {
        this.name = name;
        this.role = role;
        this.status = status;
        this.me = me;
    }

    /** Vrai si le membre a accepte l'invitation. */
    public boolean isIn() {
        return ACCEPTED.equals(status) || CONFIRMED.equals(status);
    }
}

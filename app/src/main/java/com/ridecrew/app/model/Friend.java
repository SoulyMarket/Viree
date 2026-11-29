/*
 * Projet       : RideCrew
 * Fichier      : Friend.java
 * Description  : Modele : un ami (nom, nom d'utilisateur, ville) avec son etat de relation.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Un motard de la liste d'amis ou des resultats de recherche. */
public class Friend {
    public static final int FRIEND = 0;
    public static final int REQUEST_SENT = 1;
    public static final int REQUEST_RECEIVED = 2;
    public static final int BLOCKED = 3;
    /** Resultat de recherche : pas encore ami. */
    public static final int NONE = 4;

    public final String name;
    public final String username;
    public final String city;
    public int relation;

    public Friend(String name, String username, String city, int relation) {
        this.name = name;
        this.username = username;
        this.city = city;
        this.relation = relation;
    }

    public String initial() {
        return name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
    }
}

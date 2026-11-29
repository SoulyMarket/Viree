/*
 * Projet       : Viree
 * Fichier      : Extras.java
 * Description  : Constantes des cles utilisees avec putExtra() / getStringExtra() entre les activites.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

/** Cles des donnees transmises par Intent d'une activite a l'autre. */
public final class Extras {
    private Extras() { }

    /** Identifiant (int) de la sortie ouverte. */
    public static final String RIDE_ID = "com.ridecrew.app.RIDE_ID";
    /** Vrai quand l'ecran fait partie du parcours d'inscription. */
    public static final String ONBOARDING = "com.ridecrew.app.ONBOARDING";
    /** Mode de route choisi (String). */
    public static final String MODE = "com.ridecrew.app.MODE";
    /** Destination saisie (String). */
    public static final String DESTINATION = "com.ridecrew.app.DESTINATION";
    /** Distance de la route choisie, en km (double). */
    public static final String DISTANCE_KM = "com.ridecrew.app.DISTANCE_KM";
    /** Nom de la route choisie (String). */
    public static final String ROUTE_NAME = "com.ridecrew.app.ROUTE_NAME";
    /** Raison de l'ecran de crash (String). */
    public static final String CRASH_REASON = "com.ridecrew.app.CRASH_REASON";
    /** Vrai pour envoyer l'alerte tout de suite (bouton SOS). */
    public static final String SEND_NOW = "com.ridecrew.app.SEND_NOW";
    /** Index de l onglet quitte (int) : la bulle de la barre du bas glisse depuis cet onglet. */
    public static final String NAV_FROM = "com.ridecrew.app.NAV_FROM";
    /** Nom de l'utilisateur qui vient de s'inscrire ou de se connecter (String). */
    public static final String USER_NAME = "com.ridecrew.app.USER_NAME";
}

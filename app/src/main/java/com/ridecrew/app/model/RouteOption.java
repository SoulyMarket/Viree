/*
 * Projet       : RideCrew
 * Fichier      : RouteOption.java
 * Description  : Modele : une route candidate (distance, duree, explication du choix, trace normalisee).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Une des routes proposees dans l'apercu ("Smart route", notation par regles). */
public class RouteOption {
    public final String name;
    public final double distanceKm;
    public final int durationMin;
    public final String why;
    public final float[] points;
    public final boolean best;

    public RouteOption(String name, double distanceKm, int durationMin, String why, float[] points, boolean best) {
        this.name = name;
        this.distanceKm = distanceKm;
        this.durationMin = durationMin;
        this.why = why;
        this.points = points;
        this.best = best;
    }
}

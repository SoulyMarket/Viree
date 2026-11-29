/*
 * Projet       : RideCrew
 * Fichier      : HistoryEntry.java
 * Description  : Modele : une sortie terminee de l'historique (distance, duree, vitesse max, trace, note).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Ligne de l'historique des sorties. */
public class HistoryEntry {
    public final String title;
    public final String mode;
    public final long dateMillis;
    public final double distanceKm;
    public final int durationMin;
    public final int topSpeedKmh;
    public final float[] track;
    public int stars;
    public String surface = "";
    public String traffic = "";

    public HistoryEntry(String title, String mode, long dateMillis, double distanceKm, int durationMin,
                        int topSpeedKmh, float[] track) {
        this.title = title;
        this.mode = mode;
        this.dateMillis = dateMillis;
        this.distanceKm = distanceKm;
        this.durationMin = durationMin;
        this.topSpeedKmh = topSpeedKmh;
        this.track = track;
    }
}

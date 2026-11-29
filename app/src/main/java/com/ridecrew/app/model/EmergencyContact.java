/*
 * Projet       : RideCrew
 * Fichier      : EmergencyContact.java
 * Description  : Modele : un contact d'urgence (nom, telephone, contact principal).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Personne prevenue par SMS en cas de chute. */
public class EmergencyContact {
    public final String name;
    public final String phone;
    public boolean primary;

    public EmergencyContact(String name, String phone, boolean primary) {
        this.name = name;
        this.phone = phone;
        this.primary = primary;
    }
}

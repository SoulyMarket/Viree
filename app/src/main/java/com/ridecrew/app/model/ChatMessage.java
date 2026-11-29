/*
 * Projet       : RideCrew
 * Fichier      : ChatMessage.java
 * Description  : Modele : un message du chat de groupe (texte, signal rapide ou message systeme).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.model;

/** Message affiche dans la conversation d'une sortie. */
public class ChatMessage {
    public static final int TEXT = 0;
    public static final int SIGNAL = 1;
    public static final int SYSTEM = 2;

    public final int type;
    public final String sender;
    public final String text;
    public final long time;
    public final boolean own;

    public ChatMessage(int type, String sender, String text, long time, boolean own) {
        this.type = type;
        this.sender = sender;
        this.text = text;
        this.time = time;
        this.own = own;
    }
}

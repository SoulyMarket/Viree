/*
 * Projet       : RideCrew
 * Fichier      : ContactAdapter.java
 * Description  : Adaptateur (ArrayAdapter) de la liste des contacts d'urgence, avec menu contextuel par ligne.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.model.EmergencyContact;

import java.util.List;

/** Affiche chaque contact ; le bouton "..." de la ligne declenche l'ecouteur fourni par l'activite. */
public class ContactAdapter extends ArrayAdapter<EmergencyContact> {

    /** Appele quand on touche le bouton "..." d'une ligne. */
    public interface OnMoreListener {
        void onMore(View anchor, EmergencyContact contact);
    }

    private final OnMoreListener moreListener;

    public ContactAdapter(Context context, List<EmergencyContact> items, OnMoreListener moreListener) {
        super(context, 0, items);
        this.moreListener = moreListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_contact, parent, false);
        final EmergencyContact c = getItem(position);
        TextView name = row.findViewById(R.id.contactName);
        TextView phone = row.findViewById(R.id.contactPhone);
        View more = row.findViewById(R.id.contactMore);
        if (c != null) {
            name.setText(c.primary ? getContext().getString(R.string.contacts_primary_format, c.name) : c.name);
            phone.setText(c.phone);
            more.setOnClickListener(v -> moreListener.onMore(v, c));
        }
        return row;
    }
}

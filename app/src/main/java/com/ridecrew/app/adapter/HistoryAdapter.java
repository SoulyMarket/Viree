/*
 * Projet       : RideCrew
 * Fichier      : HistoryAdapter.java
 * Description  : Adaptateur de l'historique : titre, mode, distance, duree et vitesse maximale, avec la ligne choisie mise en evidence.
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
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.util.Fmt;

import java.util.List;

/** Reutilise la disposition item_ride ; la ligne selectionnee prend le fond "option choisie". */
public class HistoryAdapter extends ArrayAdapter<HistoryEntry> {
    private int selected = -1;

    public HistoryAdapter(Context context, List<HistoryEntry> items) {
        super(context, 0, items);
    }

    public void setSelected(int index) {
        selected = index;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_ride, parent, false);
        HistoryEntry h = getItem(position);
        if (h == null) return row;
        ((TextView) row.findViewById(R.id.rideTitle)).setText(h.title);
        ((TextView) row.findViewById(R.id.rideSubtitle)).setText(getContext().getString(R.string.history_row,
                Fmt.modeLabel(getContext(), h.mode), Fmt.km(h.distanceKm), Fmt.duration(h.durationMin), h.topSpeedKmh));
        row.findViewById(R.id.rideActions).setVisibility(View.GONE);
        row.setBackgroundResource(position == selected ? R.drawable.bg_card_selected : R.drawable.bg_card);
        return row;
    }
}

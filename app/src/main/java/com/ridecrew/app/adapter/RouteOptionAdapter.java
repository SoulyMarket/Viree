/*
 * Projet       : RideCrew
 * Fichier      : RouteOptionAdapter.java
 * Description  : Adaptateur des routes candidates : distance, duree, raison du choix et mise en evidence de la route selectionnee.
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
import com.ridecrew.app.model.RouteOption;
import com.ridecrew.app.util.Fmt;

import java.util.List;

/** Liste des trois routes proposees ; {@link #setSelected(int)} change la carte entouree. */
public class RouteOptionAdapter extends ArrayAdapter<RouteOption> {
    private int selected;

    public RouteOptionAdapter(Context context, List<RouteOption> items) {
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
                : LayoutInflater.from(getContext()).inflate(R.layout.item_route_option, parent, false);
        RouteOption r = getItem(position);
        if (r == null) return row;
        ((TextView) row.findViewById(R.id.routeName)).setText(r.name);
        row.findViewById(R.id.routeBadge).setVisibility(r.best ? View.VISIBLE : View.GONE);
        ((TextView) row.findViewById(R.id.routeStats)).setText(
                getContext().getString(R.string.routes_stats, Fmt.km(r.distanceKm), Fmt.duration(r.durationMin)));
        ((TextView) row.findViewById(R.id.routeWhy)).setText(r.why);
        row.setBackgroundResource(position == selected ? R.drawable.bg_card_selected : R.drawable.bg_tile);
        return row;
    }
}

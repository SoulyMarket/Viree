/*
 * Projet       : RideCrew
 * Fichier      : RideAdapter.java
 * Description  : Adaptateur (ArrayAdapter) des sorties, en trois variantes : invitation, sortie a venir, conversation.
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
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Motion;

import java.util.List;

/** Affiche une liste de sorties. Le mode decide du sous-titre et de la presence des boutons Accept / Decline. */
public class RideAdapter extends ArrayAdapter<Ride> {
    public static final int INVITATION = 0;
    public static final int UPCOMING = 1;
    public static final int CHAT = 2;

    /** Reponse a une invitation depuis la liste. */
    public interface OnAnswerListener {
        void onAnswer(Ride ride, boolean accepted);
    }

    private final int mode;
    private final OnAnswerListener answerListener;

    public RideAdapter(Context context, List<Ride> items, int mode, @Nullable OnAnswerListener answerListener) {
        super(context, 0, items);
        this.mode = mode;
        this.answerListener = answerListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_ride, parent, false);
        final Ride ride = getItem(position);
        if (ride == null) return row;
        TextView title = row.findViewById(R.id.rideTitle);
        TextView subtitle = row.findViewById(R.id.rideSubtitle);
        View actions = row.findViewById(R.id.rideActions);
        title.setText(ride.title);
        switch (mode) {
            case INVITATION:
                subtitle.setText(getContext().getString(R.string.home_invited_by, ride.inviter, Fmt.dayTime(ride.startMillis)));
                actions.setVisibility(View.VISIBLE);
                Motion.pressable(row.findViewById(R.id.btnAccept));
                Motion.pressable(row.findViewById(R.id.btnDecline));
                row.findViewById(R.id.btnAccept).setOnClickListener(v -> {
                    if (answerListener != null) answerListener.onAnswer(ride, true);
                });
                row.findViewById(R.id.btnDecline).setOnClickListener(v -> {
                    if (answerListener != null) answerListener.onAnswer(ride, false);
                });
                break;
            case CHAT:
                subtitle.setText(getContext().getString(R.string.chats_row_subtitle, ride.members.size(), ride.memberNames()));
                actions.setVisibility(View.GONE);
                break;
            default:
                subtitle.setText(getContext().getString(R.string.home_upcoming_format,
                        Fmt.dayTime(ride.startMillis), Fmt.modeLabel(getContext(), ride.mode)));
                actions.setVisibility(View.GONE);
                break;
        }
        return row;
    }
}

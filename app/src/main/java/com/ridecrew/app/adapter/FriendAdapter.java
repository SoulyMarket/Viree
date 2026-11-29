/*
 * Projet       : RideCrew
 * Fichier      : FriendAdapter.java
 * Description  : Adaptateur de la liste d'amis : avatar, infos, bouton d'action selon la relation et menu contextuel.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.model.Friend;

import java.util.List;

/**
 * Chaque ligne montre un motard. Selon sa relation (ami, demande recue, demande envoyee, bloque) la ligne propose
 * un bouton principal (Accept, Unblock...) et le bouton "..." ouvre un PopupMenu.
 */
public class FriendAdapter extends ArrayAdapter<Friend> {

    /** Actions declenchees depuis une ligne. */
    public interface Listener {
        void onMore(View anchor, Friend friend);

        void onPrimary(Friend friend);
    }

    private final Listener listener;

    public FriendAdapter(Context context, List<Friend> items, Listener listener) {
        super(context, 0, items);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_friend, parent, false);
        final Friend f = getItem(position);
        if (f == null) return row;
        ((TextView) row.findViewById(R.id.friendAvatar)).setText(f.initial());
        ((TextView) row.findViewById(R.id.friendName)).setText(f.name);
        TextView info = row.findViewById(R.id.friendInfo);
        Button primary = row.findViewById(R.id.friendPrimary);
        View more = row.findViewById(R.id.friendMore);
        String city = f.city.isEmpty() ? "" : " · " + f.city;
        switch (f.relation) {
            case Friend.REQUEST_RECEIVED:
                info.setText(getContext().getString(R.string.friends_wants, f.username));
                primary.setVisibility(View.VISIBLE);
                primary.setText(R.string.action_accept);
                more.setVisibility(View.GONE);
                break;
            case Friend.REQUEST_SENT:
                info.setText(getContext().getString(R.string.friends_sent, f.username));
                primary.setVisibility(View.GONE);
                more.setVisibility(View.GONE);
                break;
            case Friend.NONE:
                info.setText("@" + f.username + city);
                primary.setVisibility(View.VISIBLE);
                primary.setText(R.string.friends_add);
                more.setVisibility(View.GONE);
                break;
            case Friend.BLOCKED:
                info.setText(R.string.friends_blocked_info);
                primary.setVisibility(View.VISIBLE);
                primary.setText(R.string.friends_unblock);
                more.setVisibility(View.GONE);
                break;
            default:
                info.setText("@" + f.username + city);
                primary.setVisibility(View.GONE);
                more.setVisibility(View.VISIBLE);
                break;
        }
        primary.setOnClickListener(v -> listener.onPrimary(f));
        com.ridecrew.app.util.Motion.pressable(primary);
        more.setOnClickListener(v -> listener.onMore(v, f));
        return row;
    }
}

/*
 * Projet       : RideCrew
 * Fichier      : MemberAdapter.java
 * Description  : Adaptateur des membres d'une sortie : nom, role, statut et menu du leader pour choisir le serre-file.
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
import com.ridecrew.app.model.Member;
import com.ridecrew.app.util.Ui;

import java.util.List;

/** Le bouton "..." n'apparait que pour le leader, sur les autres membres. */
public class MemberAdapter extends ArrayAdapter<Member> {

    /** Appele quand le leader touche le bouton "..." d'un membre. */
    public interface OnMoreListener {
        void onMore(View anchor, Member member);
    }

    private final boolean leaderView;
    private final OnMoreListener listener;

    public MemberAdapter(Context context, List<Member> items, boolean leaderView, OnMoreListener listener) {
        super(context, 0, items);
        this.leaderView = leaderView;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(getContext()).inflate(R.layout.item_member, parent, false);
        final Member m = getItem(position);
        if (m == null) return row;
        String name = m.me ? getContext().getString(R.string.chat_you) : m.name;
        String role = Ui.roleLabel(getContext(), m.role);
        boolean plain = Member.ROLE_MEMBER.equals(m.role) && !m.me;
        ((TextView) row.findViewById(R.id.memberName)).setText(plain ? name : getContext().getString(R.string.member_name_role, name, role));
        ((TextView) row.findViewById(R.id.memberStatus)).setText(Ui.statusLabel(getContext(), m.status));
        View more = row.findViewById(R.id.memberMore);
        boolean canEdit = leaderView && !m.me && !Member.ROLE_LEADER.equals(m.role) && !Member.DECLINED.equals(m.status);
        more.setVisibility(canEdit ? View.VISIBLE : View.INVISIBLE);
        more.setOnClickListener(v -> listener.onMore(v, m));
        return row;
    }
}

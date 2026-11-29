/*
 * Projet       : RideCrew
 * Fichier      : MessageAdapter.java
 * Description  : Adaptateur du chat : quatre types de lignes (message envoye, recu, signal rapide, message systeme).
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
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.util.Fmt;

import java.util.List;

/** Utilise getViewTypeCount() pour recycler correctement les quatre dispositions de ligne. */
public class MessageAdapter extends ArrayAdapter<ChatMessage> {
    private static final int T_OWN = 0;
    private static final int T_OTHER = 1;
    private static final int T_SIGNAL = 2;
    private static final int T_SYSTEM = 3;

    public MessageAdapter(Context context, List<ChatMessage> items) {
        super(context, 0, items);
    }

    @Override
    public int getViewTypeCount() {
        return 4;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage m = getItem(position);
        if (m == null) return T_OTHER;
        if (m.type == ChatMessage.SYSTEM) return T_SYSTEM;
        if (m.type == ChatMessage.SIGNAL) return T_SIGNAL;
        return m.own ? T_OWN : T_OTHER;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ChatMessage m = getItem(position);
        int type = getItemViewType(position);
        View row = convertView;
        if (row == null) {
            int layout;
            switch (type) {
                case T_OWN: layout = R.layout.item_msg_own; break;
                case T_SIGNAL: layout = R.layout.item_msg_signal; break;
                case T_SYSTEM: layout = R.layout.item_msg_system; break;
                default: layout = R.layout.item_msg_other; break;
            }
            row = LayoutInflater.from(getContext()).inflate(layout, parent, false);
        }
        if (m == null) return row;
        ((TextView) row.findViewById(R.id.msgText)).setText(
                type == T_SIGNAL ? getContext().getString(R.string.chat_signal_format, m.own ? getContext().getString(R.string.chat_you) : m.sender, m.text) : m.text);
        TextView time = row.findViewById(R.id.msgTime);
        if (time != null) time.setText(Fmt.time(m.time));
        TextView sender = row.findViewById(R.id.msgSender);
        if (sender != null) sender.setText(m.sender);
        return row;
    }

    @Override
    public boolean isEnabled(int position) {
        return false;
    }
}

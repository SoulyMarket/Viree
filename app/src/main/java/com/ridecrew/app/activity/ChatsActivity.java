/*
 * Projet       : Viree
 * Fichier      : ChatsActivity.java
 * Description  : Ecran de l'onglet Chats : liste des conversations (ListView + ArrayAdapter) et ouverture d'un chat par Intent.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.RideAdapter;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;

import java.util.ArrayList;
import java.util.List;

/** Liste des groupes de discussion. Chaque sortie dont on est membre a un chat. */
public class ChatsActivity extends BaseActivity {
    private final List<Ride> chats = new ArrayList<>();
    private RideAdapter adapter;

    @Override
    protected int layoutRes() {
        return R.layout.activity_chats;
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.CHATS;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        setTitle(R.string.chats_title);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);   // grand titre dans la page
        adapter = new RideAdapter(this, chats, RideAdapter.CHAT, null);
        com.ridecrew.app.util.Ui.topIcon((android.widget.TextView) findViewById(R.id.chatsEmpty), R.drawable.ic_rc_chat, 56, R.color.text_secondary);
        ListView list = findViewById(R.id.chatsList);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra(Extras.RIDE_ID, chats.get(position).id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chats.clear();
        for (Ride r : FakeData.rides) if (!r.invitation) chats.add(r);
        adapter.notifyDataSetChanged();
        findViewById(R.id.chatsEmpty).setVisibility(chats.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

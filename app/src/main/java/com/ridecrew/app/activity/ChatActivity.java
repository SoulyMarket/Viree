/*
 * Projet       : RideCrew
 * Fichier      : ChatActivity.java
 * Description  : Chat de groupe d'une sortie : messages, signaux rapides, menu d'options, et cycle de vie de l'activite (onStart a onDestroy).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ListView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.MessageAdapter;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Ui;

import java.util.List;

/**
 * Activite choisie pour la manipulation du cycle de vie (TP1, partie 6). Les cinq methodes principales sont
 * redefinies et tracees dans Logcat (filtre : RideCrewLifecycle). Test de rotation : le brouillon du message est
 * sauvegarde dans onSaveInstanceState puis restaure dans onCreate, et la liste des messages (donnees statiques)
 * est affichee de nouveau apres la recreation de l'activite.
 */
public class ChatActivity extends BaseActivity {
    private static final String TAG = "RideCrewLifecycle";
    private static final String STATE_DRAFT = "draft";

    private Ride ride;
    private List<ChatMessage> messages;
    private MessageAdapter adapter;
    private ListView list;
    private EditText input;

    @Override
    protected int layoutRes() {
        return R.layout.activity_chat;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.CHATS;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        Log.d(TAG, "ChatActivity.onCreate (recreation=" + (savedInstanceState != null) + ")");
        FakeData.init();
        ride = FakeData.rideById(getIntent().getIntExtra(Extras.RIDE_ID, 1));
        messages = FakeData.messagesFor(ride.id);
        setTitle(ride.title);
        if (getSupportActionBar() != null) getSupportActionBar().setSubtitle(ride.memberNames());

        list = findViewById(R.id.messagesList);
        input = findViewById(R.id.inputMessage);
        adapter = new MessageAdapter(this, messages);
        list.setAdapter(adapter);

        findViewById(R.id.btnSendMessage).setOnClickListener(v -> sendTyped());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendTyped();
                return true;
            }
            return false;
        });
        findViewById(R.id.chipFuel).setOnClickListener(v -> sendSignal(R.string.signal_fuel));
        findViewById(R.id.chipWait).setOnClickListener(v -> sendSignal(R.string.signal_wait));
        findViewById(R.id.chipLate).setOnClickListener(v -> sendSignal(R.string.signal_late));
        findViewById(R.id.chipBreakdown).setOnClickListener(v -> sendSignal(R.string.signal_breakdown));

        if (savedInstanceState != null) input.setText(savedInstanceState.getString(STATE_DRAFT, ""));
    }

    private void sendTyped() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        add(new ChatMessage(ChatMessage.TEXT, getString(R.string.chat_you), text, System.currentTimeMillis(), true));
        input.setText("");
    }

    private void sendSignal(int label) {
        add(new ChatMessage(ChatMessage.SIGNAL, getString(R.string.chat_you), getString(label), System.currentTimeMillis(), true));
    }

    private void add(ChatMessage m) {
        messages.add(m);
        adapter.notifyDataSetChanged();   // actualise l'affichage apres la modification des donnees
        list.setSelection(messages.size() - 1);
        list.post(() -> { int n = list.getChildCount(); if (n > 0) com.ridecrew.app.util.Motion.popIn(list.getChildAt(n - 1)); });
    }

    // ---------------------------------------------------------------- Cycle de vie
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "ChatActivity.onStart: l'activite devient visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "ChatActivity.onResume: l'activite est au premier plan et interactive");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "ChatActivity.onPause: une autre activite prend le premier plan");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "ChatActivity.onStop: l'activite n'est plus visible");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ChatActivity.onDestroy (changement de configuration=" + isChangingConfigurations() + ")");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DRAFT, input.getText().toString());
        Log.d(TAG, "ChatActivity.onSaveInstanceState: brouillon sauvegarde");
    }

    // ---------------------------------------------------------------- Menu d'options
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_chat, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ride_details) {
            Intent intent = new Intent(this, RideDetailsActivity.class);
            intent.putExtra(Extras.RIDE_ID, ride.id);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_share_meeting) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, getString(R.string.chat_share_text, ride.title, ride.meetingPoint));
            startActivity(Intent.createChooser(send, getString(R.string.chat_menu_share)));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

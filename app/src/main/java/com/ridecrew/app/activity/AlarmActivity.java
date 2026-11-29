/*
 * Projet       : Viree
 * Fichier      : AlarmActivity.java
 * Description  : Alarme "TIME TO RIDE" plein ecran sur l'ecran verrouille : sonnerie, statuts des membres, glisser pour confirmer.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.AlertSound;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.GradientBackground;
import com.ridecrew.app.view.SlideToConfirmView;

/**
 * S'affiche par-dessus l'ecran de verrouillage. Sonne et vibre jusqu'a une action ou 10 minutes ;
 * sans reponse, le statut de l'utilisateur passe a "missed" et un message systeme est ajoute au chat.
 */
public class AlarmActivity extends BaseActivity {
    private static final long TIMEOUT_MS = 10 * 60 * 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private AlertSound sound;
    private Ride ride;
    private boolean answered;

    private final Runnable timeout = () -> {
        if (answered) return;
        answered = true;
        stopAlarm();
        Member me = ride.me();
        if (me != null) me.status = Member.MISSED;
        FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.alarm_missed_message), System.currentTimeMillis(), false));
        Ui.toast(this, R.string.alarm_missed_toast);
        finish();
    };

    @Override
    protected int layoutRes() {
        return R.layout.activity_alarm;
    }

    @Override
    protected int transitionAxis() {
        return com.google.android.material.transition.platform.MaterialSharedAxis.Y;
    }

    @Override
    protected int backgroundKind() {
        return GradientBackground.ALARM;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        com.ridecrew.app.util.Ui.showOverLockScreen(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FakeData.init();
        ride = FakeData.rideById(getIntent().getIntExtra(Extras.RIDE_ID, 1));
        ((TextView) findViewById(R.id.alarmClock)).setText(Fmt.time(ride.startMillis));
        ((TextView) findViewById(R.id.alarmTitle)).setText(ride.title);
        buildStatusTable();

        SlideToConfirmView slide = findViewById(R.id.slideConfirm);
        slide.setOnConfirmedListener(this::confirm);
        findViewById(R.id.btnCantMakeIt).setOnClickListener(v -> Ui.show(new AlertDialog.Builder(this)
                .setTitle(R.string.alarm_cant_title)
                .setMessage(R.string.alarm_cant_message)
                .setPositiveButton(R.string.alarm_cant, (d, w) -> {
                    answered = true;
                    stopAlarm();
                    Member me = ride.me();
                    if (me != null) me.status = Member.DECLINED;
                    FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.alarm_declined_message), System.currentTimeMillis(), false));
                    finish();
                })
                .setNegativeButton(R.string.action_cancel, null)
                ));

        Motion.pulse(findViewById(R.id.alarmClock), 1.02f, 1400);
        sound = new AlertSound(this);
        sound.start(false);
        handler.postDelayed(timeout, TIMEOUT_MS);
    }

    /** Tableau (TableLayout) des statuts : une ligne par membre, mise a jour apres chaque confirmation. */
    private void buildStatusTable() {
        TableLayout table = findViewById(R.id.statusTable);
        table.removeAllViews();
        for (Member m : ride.members) {
            TableRow row = new TableRow(this);
            row.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            TextView name = new TextView(this);
            name.setText(m.me ? getString(R.string.chat_you) : m.name);
            TextView status = new TextView(this);
            boolean in = m.isIn();
            status.setText(in ? R.string.status_confirmed : R.string.alarm_waiting);
            status.setTextColor(ContextCompat.getColor(this, in ? R.color.accent : R.color.text_secondary));
            status.setGravity(Gravity.END);
            row.addView(name);
            row.addView(status);
            table.addView(row);
        }
    }

    private void confirm() {
        if (answered) return;
        answered = true;
        stopAlarm();
        Member me = ride.me();
        if (me != null) me.status = Member.CONFIRMED;
        FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.alarm_confirmed_message), System.currentTimeMillis(), false));
        buildStatusTable();
        Intent intent = new Intent(this, PreRideCheckActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        startActivity(intent);
        finish();
    }

    private void stopAlarm() {
        handler.removeCallbacks(timeout);
        if (sound != null) sound.stop();
    }

    @Override
    protected void onDestroy() {
        stopAlarm();
        super.onDestroy();
    }
}

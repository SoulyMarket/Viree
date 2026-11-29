/*
 * Projet       : Viree
 * Fichier      : CrashActivity.java
 * Description  : Alerte de crash plein ecran : compte a rebours, alarme au volume maximum, glisser "I'm okay", envoi de l'alerte et "I'm safe".
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.util.AlertSound;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.view.CountdownRingView;
import com.ridecrew.app.util.Prefs;
import com.ridecrew.app.view.GradientBackground;
import com.ridecrew.app.view.SlideToConfirmView;

/**
 * S'affiche sur l'ecran verrouille. Trois etats : WAITING (compte a rebours), SENT (alerte envoyee) et SAFE
 * (l'utilisateur va bien). Le compte a rebours dure le nombre de secondes choisi dans les reglages (10 a 60).
 * L'envoi des SMS et l'alerte au groupe sont simules ici ; ils seront branches plus tard (SmsManager, base de donnees).
 */
public class CrashActivity extends BaseActivity {
    private static final int WAITING = 0;
    private static final int SENT = 1;
    private static final int SAFE = 2;

    private int state = WAITING;
    private CountDownTimer timer;
    private AlertSound sound;
    private int rideId;

    private TextView seconds;
    private TextView message;
    private View countdownBox;
    private Button sendNow;
    private Button back;
    private SlideToConfirmView slide;

    @Override
    protected int layoutRes() {
        return R.layout.activity_crash;
    }

    @Override
    protected int transitionAxis() {
        return com.google.android.material.transition.platform.MaterialSharedAxis.Y;
    }

    @Override
    protected int backgroundKind() {
        return GradientBackground.CRASH;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        com.ridecrew.app.util.Ui.showOverLockScreen(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        FakeData.init();

        rideId = getIntent().getIntExtra(Extras.RIDE_ID, 1);
        String reason = getIntent().getStringExtra(Extras.CRASH_REASON);
        ((TextView) findViewById(R.id.crashReason)).setText(reason != null ? reason : getString(R.string.crash_reason_default));
        seconds = findViewById(R.id.crashSeconds);
        message = findViewById(R.id.crashMessage);
        countdownBox = findViewById(R.id.countdownBox);
        sendNow = findViewById(R.id.btnSendHelp);
        back = findViewById(R.id.btnBackToRide);
        slide = findViewById(R.id.slideOkay);
        slide.setTrackBorder(getColor(R.color.selected_border), 2 * getResources().getDisplayMetrics().density);

        Motion.pulse(findViewById(R.id.crashIcon), 1.06f, 900);
        sound = new AlertSound(this);
        sound.start(true);   // volume maximum sur le flux alarme + vibration continue

        slide.setOnConfirmedListener(() -> {
            if (state == WAITING) markOkay();
            else if (state == SENT) markSafe();
        });
        sendNow.setOnClickListener(v -> sendAlert());
        back.setOnClickListener(v -> finish());

        if (getIntent().getBooleanExtra(Extras.SEND_NOW, false)) {
            sendAlert();
        } else {
            startCountdown(Prefs.countdownSeconds(this));
        }
    }

    private void startCountdown(final int totalSeconds) {
        seconds.setText(String.valueOf(totalSeconds));
        ((CountdownRingView) findViewById(R.id.crashRing)).start(totalSeconds * 1000L);
        timer = new CountDownTimer(totalSeconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                seconds.setText(String.valueOf((millisUntilFinished + 999) / 1000));
                Motion.pop(seconds);
            }

            @Override
            public void onFinish() {
                seconds.setText("0");
                sendAlert();
            }
        }.start();
    }

    /** "I'm okay" : annule l'alerte (fausse alerte enregistree dans le chat). */
    private void markOkay() {
        cancelTimer();
        sound.stop();
        state = SAFE;
        FakeData.messagesFor(rideId).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.crash_false_alarm), System.currentTimeMillis(), false));
        showSafe(getString(R.string.crash_glad_okay), false);
    }

    /** Fin du compte a rebours ou « Envoyer les secours maintenant » : contacts et groupe sont alertes. */
    private void sendAlert() {
        if (state != WAITING) return;
        cancelTimer();
        ((CountdownRingView) findViewById(R.id.crashRing)).stop();
        state = SENT;
        FakeData.messagesFor(rideId).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.crash_chat_alert), System.currentTimeMillis(), false));
        countdownBox.setVisibility(View.GONE);
        sendNow.setVisibility(View.GONE);
        message.setText(R.string.crash_message_sent);
        message.setTextSize(20);
        slide.setText(getString(R.string.crash_slide_safe));
    }

    /** "I'm safe, tell everyone" apres l'envoi. */
    private void markSafe() {
        sound.stop();
        state = SAFE;
        FakeData.messagesFor(rideId).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.crash_chat_safe), System.currentTimeMillis(), false));
        showSafe(getString(R.string.crash_everyone_told), true);
    }

    private void showSafe(String text, boolean afterSend) {
        countdownBox.setVisibility(View.GONE);
        sendNow.setVisibility(View.GONE);
        slide.setVisibility(View.GONE);
        message.setText(text);
        message.setTextSize(20);
        back.setVisibility(View.VISIBLE);
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        if (sound != null) sound.stop();
        super.onDestroy();
    }
}

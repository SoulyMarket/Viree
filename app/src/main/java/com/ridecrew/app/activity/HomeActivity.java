/*
 * Projet       : Viree
 * Fichier      : HomeActivity.java
 * Description  : Ecran d'accueil (onglet Rides) : prochaine sortie, invitations (Accept/Decline) et sorties a venir.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.RideAdapter;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.NonScrollListView;

import java.util.ArrayList;
import java.util.List;

/**
 * Accueil de l'application. Les donnees viennent de {@link FakeData}. Accepter ou refuser une invitation modifie
 * les listes puis rafraichit les adaptateurs. Ouvre le detail d'une sortie avec putExtra(RIDE_ID).
 */
public class HomeActivity extends BaseActivity {
    private final List<Ride> invitations = new ArrayList<>();
    private final List<Ride> upcoming = new ArrayList<>();
    private RideAdapter invitationAdapter;
    private RideAdapter upcomingAdapter;
    private Ride next;

    @Override
    protected int layoutRes() {
        return R.layout.activity_home;
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.RIDES;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        setTitle(R.string.home_title);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);   // le grand titre est dans la page
        ((TextView) findViewById(R.id.homeGreeting)).setText(R.string.home_greeting);

        invitationAdapter = new RideAdapter(this, invitations, RideAdapter.INVITATION, this::answerInvitation);
        upcomingAdapter = new RideAdapter(this, upcoming, RideAdapter.UPCOMING, null);
        NonScrollListView invitationsList = findViewById(R.id.invitationsList);
        NonScrollListView upcomingList = findViewById(R.id.upcomingList);
        invitationsList.setAdapter(invitationAdapter);
        upcomingList.setAdapter(upcomingAdapter);
        upcomingList.setOnItemClickListener((p, v, position, id) -> openRide(upcoming.get(position)));
        invitationsList.setOnItemClickListener((p, v, position, id) -> openRide(invitations.get(position)));

        findViewById(R.id.btnOpenRide).setOnClickListener(v -> {
            if (next != null) openRide(next);
        });
        findViewById(R.id.btnPlan).setOnClickListener(v -> startActivity(new Intent(this, PlanRideActivity.class)));
        Ui.iconText((TextView) findViewById(R.id.btnPlan), R.drawable.ic_rc_add_ride, 24);
        Ui.topIcon((TextView) findViewById(R.id.homeEmpty), R.drawable.ic_rc_speed, 56, R.color.text_secondary);
    }

    /** Retour a l'accueil depuis un autre onglet (CLEAR_TOP) : la bulle glisse de l'onglet quitte jusqu'a Rides. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        BottomNav.animateFrom(this, BottomNav.RIDES, intent.getIntExtra(Extras.NAV_FROM, BottomNav.NONE));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        invitations.clear();
        upcoming.clear();
        next = FakeData.nextRide();
        for (Ride r : FakeData.rides) {
            if (r.invitation) invitations.add(r);
            else if (r != next) upcoming.add(r);
        }
        invitationAdapter.notifyDataSetChanged();
        upcomingAdapter.notifyDataSetChanged();

        TextView subtitle = findViewById(R.id.homeSubtitle);
        if (next == null) {
            subtitle.setText(R.string.home_subtitle_none);
        } else {
            int days = Fmt.daysUntil(next.startMillis, System.currentTimeMillis());
            subtitle.setText(days <= 0 ? getString(R.string.home_subtitle_today)
                    : getResources().getQuantityString(R.plurals.home_subtitle_days, days, days));
        }

        View card = findViewById(R.id.nextCard);
        if (next == null) {
            card.setVisibility(View.GONE);
        } else {
            card.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.nextLabel)).setText(getString(R.string.home_next_label, Fmt.shortDayTime(next.startMillis)));
            ((TextView) findViewById(R.id.nextTitle)).setText(next.title);
            ((TextView) findViewById(R.id.nextMeta)).setText(getString(R.string.home_next_meta, Fmt.modeLabel(this, next.mode), next.startName));
            List<String> pending = next.pendingNames();
            ((TextView) findViewById(R.id.nextMembers)).setText(pending.isEmpty()
                    ? getString(R.string.home_members_all_in, next.countIn())
                    : getString(R.string.home_members_pending, next.countIn(), pending.size(), android.text.TextUtils.join(", ", pending)));
        }
        findViewById(R.id.invitationsTitle).setVisibility(invitations.isEmpty() ? View.GONE : View.VISIBLE);
        findViewById(R.id.upcomingTitle).setVisibility(upcoming.isEmpty() ? View.GONE : View.VISIBLE);
        findViewById(R.id.homeEmpty).setVisibility(next == null && invitations.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openRide(Ride ride) {
        Intent intent = new Intent(this, RideDetailsActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        startActivity(intent);
    }

    private void answerInvitation(final Ride ride, boolean accepted) {
        if (accepted) {
            ride.invitation = false;
            Member me = ride.me();
            if (me != null) me.status = Member.ACCEPTED;
            FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.chat_system_joined), System.currentTimeMillis(), false));
            Ui.toast(this, getString(R.string.home_accepted, ride.title));
            refresh();
        } else {
            Ui.show(new AlertDialog.Builder(this)
                    .setTitle(R.string.home_decline_title)
                    .setMessage(getString(R.string.home_decline_message, ride.title))
                    .setPositiveButton(R.string.action_decline, (d, w) -> {
                        FakeData.rides.remove(ride);
                        Ui.toast(this, R.string.home_declined);
                        refresh();
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    );
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_plan) {
            startActivity(new Intent(this, PlanRideActivity.class));
            return true;
        } else if (id == R.id.action_refresh) {
            refresh();
            Ui.toast(this, R.string.home_refreshed);
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

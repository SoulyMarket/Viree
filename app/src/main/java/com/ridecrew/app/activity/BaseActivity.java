/*
 * Projet       : Viree
 * Fichier      : BaseActivity.java
 * Description  : Activite de base : barres systeme transparentes (edge to edge), degrade de fond, Toolbar, marges et barre du bas.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.app.ActivityOptions;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.transition.Transition;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.transition.platform.MaterialSharedAxis;
import com.ridecrew.app.R;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.view.GradientBackground;

/**
 * Toutes les activites de RideCrew heritent de cette classe. Elle applique le design commun :
 * barres systeme transparentes, degrade plein ecran, Toolbar avec titre et bouton retour, et barre de
 * navigation du bas (Rides, Chats, Map, Profile) quand l'ecran en a une.
 * Les sous-classes decrivent seulement leur layout puis initialisent leurs composants dans {@link #onReady}.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @LayoutRes
    protected abstract int layoutRes();

    /** Appele une fois le layout charge. Equivalent du corps de onCreate pour les sous-classes. */
    protected abstract void onReady(@Nullable Bundle savedInstanceState);

    protected int backgroundKind() {
        return GradientBackground.DEFAULT;
    }

    /** Affiche la fleche retour dans la Toolbar. */
    protected boolean showUpButton() {
        return true;
    }

    /** Onglet a surligner dans la barre du bas, ou {@link BottomNav#NONE} si l'ecran n'a pas de barre. */
    protected int bottomTab() {
        return BottomNav.NONE;
    }

    /** Axe de la transition entre ecrans : X (glissement lateral) par defaut, Y (montee) pour les ecrans plein ecran. */
    protected int transitionAxis() {
        return MaterialSharedAxis.X;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(layoutRes());
        configureTransitions();
        getWindow().setBackgroundDrawable(GradientBackground.create(this, backgroundKind()));

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(showUpButton());
                getSupportActionBar().setDisplayShowTitleEnabled(true);
            }
            if (showUpButton()) {
                toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
                toolbar.setNavigationContentDescription(R.string.action_back);
            }
        }

        View bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null && bottomTab() != BottomNav.NONE) {
            BottomNav.setup(this, bottomTab());
        } else if (bottomNav != null) {
            bottomNav.setVisibility(View.GONE);
            bottomNav = null;
        }
        applyInsets(findViewById(R.id.root), bottomNav);

        onReady(savedInstanceState);

        // Mouvement commun : seul l'effet d'appui est garde ici ; l'entree de l'ecran est geree par les transitions Material.
        Motion.pressAll(findViewById(R.id.root));
    }

    /** Transitions Material entre activites (axe partage) ; coupees quand l'utilisateur a desactive les animations. */
    private void configureTransitions() {
        Window w = getWindow();
        if (!Motion.enabled()) {
            w.setEnterTransition(null);
            w.setExitTransition(null);
            w.setReturnTransition(null);
            w.setReenterTransition(null);
            return;
        }
        int axis = transitionAxis();
        w.setEnterTransition(axisTransition(axis, true));
        w.setExitTransition(axisTransition(axis, true));
        w.setReturnTransition(axisTransition(axis, false));
        w.setReenterTransition(axisTransition(axis, false));
        w.setAllowEnterTransitionOverlap(true);
        w.setAllowReturnTransitionOverlap(true);
    }

    private Transition axisTransition(int axis, boolean forward) {
        MaterialSharedAxis t = new MaterialSharedAxis(axis, forward);
        t.excludeTarget(android.R.id.statusBarBackground, true);
        t.excludeTarget(android.R.id.navigationBarBackground, true);
        return t;
    }

    /** Toute navigation passe par la transition de scene, sauf si l'appelant a deja choisi son animation (barre du bas). */
    @Override
    public void startActivity(Intent intent, @Nullable Bundle options) {
        if (options == null && Motion.enabled()) {
            options = ActivityOptions.makeSceneTransitionAnimation(this).toBundle();
        }
        super.startActivity(intent, options);
    }

    /**
     * Ajoute aux marges existantes la hauteur des barres systeme et du clavier, pour que le contenu
     * ne passe jamais sous la barre d'etat, la barre de navigation ou le clavier.
     */
    private void applyInsets(@Nullable View root, @Nullable View bottomNav) {
        if (root == null) return;
        final int baseL = root.getPaddingLeft();
        final int baseT = root.getPaddingTop();
        final int baseR = root.getPaddingRight();
        final int baseB = root.getPaddingBottom();
        final int navMargin = getResources().getDimensionPixelSize(R.dimen.nav_margin);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean keyboard = ime.bottom > 0;
            int bottom = bottomNav != null ? (keyboard ? ime.bottom : 0) : Math.max(bars.bottom, ime.bottom);
            v.setPadding(baseL + bars.left, baseT + bars.top, baseR + bars.right, baseB + bottom);
            if (bottomNav != null) {
                // Barre flottante : la hauteur de la barre systeme devient une marge sous la pilule, et la pilule
                // disparait quand le clavier est ouvert pour laisser toute la place au champ de saisie.
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) bottomNav.getLayoutParams();
                lp.bottomMargin = navMargin + bars.bottom;
                bottomNav.setLayoutParams(lp);
                bottomNav.setVisibility(keyboard ? View.GONE : View.VISIBLE);
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

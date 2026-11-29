/*
 * Projet       : Viree
 * Fichier      : BaseActivity.java
 * Description  : Activite de base : barres systeme transparentes (edge to edge), degrade de fond, Toolbar, marges et barre du bas.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(layoutRes());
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

        // Mouvement commun a tous les ecrans : effet d'appui sur les boutons et entree en cascade du contenu.
        View root = findViewById(R.id.root);
        Motion.pressAll(root);
        if (savedInstanceState == null) {      // pas de rejeu apres une rotation d'ecran
            Motion.enterScreen(root);
            if (toolbar != null) Motion.enter(toolbar, 0);
        }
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

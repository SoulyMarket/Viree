/*
 * Projet       : Viree
 * Fichier      : UiBlurTest.java
 * Description  : Le flou derriere les boites de dialogue ne doit jamais faire planter l'app, quelle que soit la version d'Android.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;

import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.activity.HomeActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UiBlurTest {

    private void showAndBlur() {
        Activity a = Robolectric.buildActivity(HomeActivity.class).setup().get();
        AlertDialog d = Ui.show(new AlertDialog.Builder(a).setTitle("Titre").setMessage("Message"));
        assertNotNull(d);
        assertTrue(d.isShowing());
        Ui.applyWindowBlur(new Dialog(a));   // un dialogue jamais affiche ne doit pas planter non plus
        Ui.applyWindowBlur(null);
    }

    @Test @Config(sdk = 26) public void blurIsNoOpOnApi26() { showAndBlur(); }

    @Test @Config(sdk = 34) public void blurDoesNotCrashOnApi34() { showAndBlur(); }
}

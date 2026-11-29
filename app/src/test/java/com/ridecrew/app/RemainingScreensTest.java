/*
 * Projet       : Viree
 * Fichier      : RemainingScreensTest.java
 * Description  : Ecrans restants : grands titres des onglets Chats et Profil, plus aucun ancien style de titre, chat sans filet.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.widget.TextView;

import com.ridecrew.app.activity.ChatsActivity;
import com.ridecrew.app.activity.ProfileActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class RemainingScreensTest {

    @Test
    public void chatsTabHasBigTitle() {
        ChatsActivity a = Robolectric.buildActivity(ChatsActivity.class).setup().get();
        TextView title = a.findViewById(R.id.chatsTitle);
        assertEquals(a.getString(R.string.chats_title), title.getText().toString());
        assertTrue(title.getLetterSpacing() < 0f);
    }

    @Test
    public void profileTabHasBigTitle() {
        ProfileActivity a = Robolectric.buildActivity(ProfileActivity.class).setup().get();
        TextView title = a.findViewById(R.id.profileTitle);
        assertEquals(a.getString(R.string.profile_title), title.getText().toString());
        assertTrue(title.getLetterSpacing() < 0f);
    }

    @Test
    public void removedTitleStylesAreGoneEverywhere() throws IOException {
        List<String> offenders = new ArrayList<>();
        for (File f : DesignRulesTest.files(DesignRulesTest.main(), ".xml", ".java")) {
            String t = DesignRulesTest.text(f);
            for (String s : new String[]{"Text.Section17", "Text.Title26", "Text.Title28"}) {
                if (t.contains(s)) offenders.add(f.getName() + " -> " + s);
            }
        }
        assertEquals("Anciens styles encore references : " + offenders, 0, offenders.size());
    }

    @Test
    public void chatHasNoDividerLine() throws IOException {
        String t = DesignRulesTest.text(new File(DesignRulesTest.main(), "res/layout/activity_chat.xml"));
        assertTrue(!t.contains("@color/divider"));
    }
}

/*
 * Projet       : Viree
 * Fichier      : DesignRulesTest.java
 * Description  : Garde-fous du design : une seule police (Arimo), aucun degrade en dehors des boutons, surfaces en verre.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Tests JVM simples qui lisent les fichiers sources : ils echouent si une regle du design est cassee. */
public class DesignRulesTest {

    public static File main() {
        File f = new File("src/main");
        return f.exists() ? f : new File("app/src/main");
    }

    public static List<File> files(File dir, String... extensions) throws IOException {
        List<File> out = new ArrayList<>();
        if (!dir.exists()) return out;
        try (Stream<java.nio.file.Path> s = Files.walk(dir.toPath())) {
            for (java.nio.file.Path p : s.collect(Collectors.toList())) {
                String n = p.getFileName().toString();
                for (String e : extensions) {
                    if (n.endsWith(e) && p.toFile().isFile()) out.add(p.toFile());
                }
            }
        }
        return out;
    }

    public static String text(File f) throws IOException {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test
    public void onlyArimoFontsAreReferenced() throws IOException {
        String[] removed = {"inter_regular", "inter_medium", "inter_semibold", "space_grotesk"};
        List<String> offenders = new ArrayList<>();
        for (File f : files(main(), ".xml", ".java")) {
            String t = text(f);
            for (String r : removed) {
                if (t.contains(r)) offenders.add(f.getName() + " -> " + r);
            }
        }
        assertEquals("References a des polices supprimees : " + offenders, 0, offenders.size());
        for (File f : files(new File(main(), "res/font"), ".ttf")) {
            assertTrue("Police inattendue : " + f.getName(),
                    f.getName().startsWith("arimo_") || f.getName().startsWith("material_symbols"));
        }
    }

    /** Seuls les boutons ont droit a un degrade : fichiers bg_button_*, bg_toggle*, bg_slide* et la piste du curseur. */
    @Test
    public void noGradientOutsideButtons() throws IOException {
        List<String> offenders = new ArrayList<>();
        for (File f : files(new File(main(), "res"), ".xml")) {
            String n = f.getName();
            boolean allowed = n.startsWith("bg_button_") || n.startsWith("bg_toggle") || n.startsWith("bg_slide");
            if (!allowed && text(f).contains("<gradient")) offenders.add(n);
        }
        for (File f : files(new File(main(), "java"), ".java")) {
            String t = text(f);
            boolean allowed = f.getName().equals("SlideToConfirmView.java");
            if (!allowed && (t.contains("LinearGradient") || t.contains("RadialGradient") || t.contains("SweepGradient"))) {
                offenders.add(f.getName());
            }
        }
        assertEquals("Degrade interdit hors boutons : " + offenders, 0, offenders.size());
    }

    @Test
    public void cardFamilyUsesGlass() throws IOException {
        String[] cards = {"bg_card", "bg_card_raised", "bg_card_selected", "bg_tile", "bg_chip", "bg_input", "bg_notice", "bg_dialog"};
        for (String c : cards) {
            String t = text(new File(main(), "res/drawable/" + c + ".xml"));
            assertTrue(c + " doit utiliser le verre", t.contains("glass_fill") || t.contains("glass_edge") || t.contains("@drawable/bg_glass"));
        }
        assertTrue(new File(main(), "res/drawable/bg_glass.xml").exists());
    }

    @Test
    public void primaryButtonIsTheGradientWithStates() throws IOException {
        String t = text(new File(main(), "res/drawable/bg_button_primary.xml"));
        assertTrue("etat appuye", t.contains("state_pressed"));
        assertTrue("etat desactive", t.contains("state_enabled"));
        assertTrue("degrade haut", t.contains("@color/btn_top"));
        assertTrue("degrade bas", t.contains("@color/btn_bottom"));
        assertTrue("forme pilule", t.contains("@dimen/radius_button"));
    }

    @Test
    public void ghostButtonHasNoGradient() throws IOException {
        assertTrue(!text(new File(main(), "res/drawable/bg_button_outline.xml")).contains("<gradient"));
        assertTrue(text(new File(main(), "res/drawable/bg_button_outline.xml")).contains("glass_edge"));
    }

    /** Le fond translucide des dialogues ne doit exister que quand le flou est reellement actif (jamais pour les menus ni les selecteurs). */
    @Test
    public void dialogFillIsOpaqueUnlessBlurIsActive() throws IOException {
        assertTrue("pas de couleur translucide globale en values-v31", !new File(main(), "res/values-v31/colors.xml").exists());
        String colors = text(new File(main(), "res/values/colors.xml"));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("name=\"dialog_fill\">#([0-9A-Fa-f]{2})").matcher(colors);
        assertTrue(m.find());
        assertTrue("dialog_fill doit etre quasi opaque", Integer.parseInt(m.group(1), 16) >= 0xE0);
        assertTrue(new File(main(), "res/drawable/bg_dialog_blur.xml").exists());
    }

    @Test
    public void toolbarTitleIsCompact() throws IOException {
        String styles = text(new File(main(), "res/values/styles.xml"));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "name=\"ToolbarTitle\"[^>]*>(.*?)</style>", java.util.regex.Pattern.DOTALL).matcher(styles);
        assertTrue(m.find());
        java.util.regex.Matcher size = java.util.regex.Pattern.compile("textSize\">(\\d+)sp").matcher(m.group(1));
        assertTrue(size.find());
        assertTrue("titre de Toolbar trop grand pour une barre de 56dp a 200 % : " + size.group(1) + "sp",
                Integer.parseInt(size.group(1)) <= 22);
    }

    /** AppCompat gonfle EditText en AppCompatEditText, qui lit l'attribut editTextStyle (sans prefixe android:) : sans lui les champs restent soulignes. */
    @Test
    public void editTextsUseTheGlassInputStyle() throws IOException {
        String styles = text(new File(main(), "res/values/styles.xml"));
        assertTrue(styles.contains("<item name=\"editTextStyle\">@style/Widget.RC.Input</item>"));
    }

    /** Une rangee horizontale de boutons doit avoir baselineAligned=false, sinon un bouton a deux lignes est rogne. */
    @Test
    public void buttonRowsAreNotBaselineAligned() throws IOException {
        java.util.regex.Pattern row = java.util.regex.Pattern.compile(
                "<LinearLayout\\b([^>]*android:orientation=\"horizontal\"[^>]*)>\\s*(?:<!--.*?-->\\s*)*<Button", java.util.regex.Pattern.DOTALL);
        List<String> offenders = new ArrayList<>();
        for (File f : files(new File(main(), "res/layout"), ".xml")) {
            java.util.regex.Matcher m = row.matcher(text(f));
            while (m.find()) if (!m.group(1).contains("baselineAligned=\"false\"")) offenders.add(f.getName());
        }
        assertEquals("Rangees de boutons alignees sur la ligne de base : " + offenders, 0, offenders.size());
    }

    @Test
    public void scrollViewsHideTheirScrollbar() throws IOException {
        java.util.regex.Pattern sv = java.util.regex.Pattern.compile("<ScrollView\\b([^>]*)>", java.util.regex.Pattern.DOTALL);
        List<String> offenders = new ArrayList<>();
        for (File f : files(new File(main(), "res/layout"), ".xml")) {
            java.util.regex.Matcher m = sv.matcher(text(f));
            while (m.find()) if (!m.group(1).contains("android:scrollbars=\"none\"")) offenders.add(f.getName());
        }
        assertEquals("ScrollView avec barre visible : " + offenders, 0, offenders.size());
    }

    @Test
    public void arimoFontFilesExist() {
        for (String name : new String[]{"arimo_regular.ttf", "arimo_bold.ttf"}) {
            File f = new File(main(), "res/font/" + name);
            assertTrue(name + " est absent", f.exists());
            assertTrue(name + " est trop petit : " + f.length(), f.length() > 100_000);
        }
    }
}

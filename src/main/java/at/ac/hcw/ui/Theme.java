package at.ac.hcw.ui;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;

public final class Theme {

    public static final String APP_CSS = "/at/ac/hcw/app.css";

    public static final List<String> FONTS = List.of(
            "/fonts/SourceSerif4-Semibold.ttf",
            "/fonts/SourceSerif4-Bold.ttf",
            "/fonts/IBMPlexSans-Regular.ttf",
            "/fonts/IBMPlexSans-Medium.ttf",
            "/fonts/IBMPlexSans-Bold.ttf");

    private static final Logger LOG = Logger.getLogger(Theme.class.getName());

    private Theme() {
    }

    public static List<String> loadFonts(List<String> paths) {
        List<String> families = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        for (String path : paths) {
            try (InputStream in = Theme.class.getResourceAsStream(path)) {
                Font font = in == null ? null : Font.loadFont(in, 12);
                if (font == null) {
                    failed.add(path);
                } else {
                    families.add(font.getFamily());
                }
            } catch (IOException e) {
                failed.add(path);
            }
        }
        if (!failed.isEmpty()) {
            LOG.warning("Schriften nicht geladen, Ersatzschriften werden verwendet: " + failed);
        } else {
            LOG.info("Schriften geladen: " + families);
        }
        return families;
    }

    public static void apply(Scene scene) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        scene.getStylesheets().add(Theme.class.getResource(APP_CSS).toExternalForm());
    }
}

package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CoverColourTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void coverIsDarkWagnerGreen() throws InterruptedException {
        Object fill = FxTestSupport.onFx(() -> {
            Region cover = new Region();
            cover.getStyleClass().add("cover");
            Scene scene = new Scene(new Group(cover));
            scene.getStylesheets().add(Theme.class.getResource(Theme.APP_CSS).toExternalForm());
            cover.applyCss();
            return cover.getBackground().getFills().get(0).getFill();
        });
        assertEquals(Color.web("#173B30"), fill);
    }
}

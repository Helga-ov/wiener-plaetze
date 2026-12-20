package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import at.ac.hcw.Category;
import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CategoryBarTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void valueMovesUnderBarWhenCompact() throws InterruptedException {
        Texts texts = Texts.of(Locale.GERMAN);
        CategoryBar bar = FxTestSupport.onFx(() -> new CategoryBar(new Row(Category.GRUEN, 75, 6, 55, 41, "x"), texts));
        assertEquals(2, GridPane.getColumnIndex(bar.valueNode()));
        FxTestSupport.onFx(() -> {
            bar.setCompact(true);
            return null;
        });
        assertEquals(1, GridPane.getColumnIndex(bar.valueNode()));
        assertEquals(1, GridPane.getRowIndex(bar.valueNode()));
    }

    @Test
    void valueStaysInsideNarrowWideRow() throws InterruptedException {
        Texts texts = Texts.of(Locale.GERMAN);
        double right = FxTestSupport.onFx(() -> {
            CategoryBar bar = new CategoryBar(new Row(Category.OEFFI, 100, 12, 25, 25, "x"), texts);
            new Scene(new Group(bar));
            bar.resize(646, 40);
            bar.applyCss();
            bar.layout();
            return bar.valueNode().getBoundsInParent().getMaxX();
        });
        assertTrue(right <= 646, "value ends at " + right);
    }
}

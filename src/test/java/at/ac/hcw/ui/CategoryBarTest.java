package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;

import at.ac.hcw.Category;
import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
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
}

package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;

import at.ac.hcw.Category;
import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RankedBarsTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void eachBarGrowsInExactlyOnce() throws InterruptedException {
        long scales = FxTestSupport.onFx(() -> {
            Texts texts = Texts.of(Locale.GERMAN);
            RankedBars bars = new RankedBars(List.of(
                    new Row(Category.KULTUR, 100, 46, 40, 40, "a"),
                    new Row(Category.OEFFI, 100, 12, 30, 30, "b")), texts);
            return bars.lookupAll(".bar-fill").stream()
                    .mapToLong(n -> n.getTransforms().stream().filter(t -> t instanceof Scale).count())
                    .max().orElse(0);
        });
        assertEquals(1, scales);
    }
}

package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import at.ac.hcw.Category;

class FilledSliderTest {

    @BeforeAll
    static void fx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void fillFollowsValue() throws InterruptedException {
        FilledSlider s = FxTestSupport.onFx(() -> new FilledSlider(Category.GRUEN, 20));
        assertEquals(0.20, s.fillFraction(), 1e-9);
        FxTestSupport.onFx(() -> {
            s.slider().setValue(65);
            return null;
        });
        assertEquals(0.65, s.fillFraction(), 1e-9);
    }
}

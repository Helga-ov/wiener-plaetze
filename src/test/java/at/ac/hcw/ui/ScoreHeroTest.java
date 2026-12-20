package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Locale;

import at.ac.hcw.Texts;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ScoreHeroTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void scoreIsNotAFocusStop() throws InterruptedException {
        Texts texts = Texts.of(Locale.GERMAN);
        ScoreHero hero = FxTestSupport.onFx(() -> new ScoreHero(49, "Mittel", "Mittel", texts));
        assertFalse(hero.isFocusTraversable());
        assertEquals("Score 49 von 100, Mittel", hero.getAccessibleText());
    }
}

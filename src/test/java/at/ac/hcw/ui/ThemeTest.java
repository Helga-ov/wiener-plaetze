package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ThemeTest {

    @Test
    void missingFontsDoNotThrow() {
        assertTrue(Theme.loadFonts(List.of("/fonts/nope.ttf")).isEmpty());
    }

    @Test
    void bundledFontsExist() {
        assertEquals(5, Theme.FONTS.size());
        Theme.FONTS.forEach(p -> assertNotNull(Theme.class.getResource(p), p));
    }

    @Test
    void appCssExists() {
        assertNotNull(Theme.class.getResource(Theme.APP_CSS));
    }
}

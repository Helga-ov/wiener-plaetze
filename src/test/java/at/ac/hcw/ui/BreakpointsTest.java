package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BreakpointsTest {

    @Test
    void compactWhenNarrowOrLow() {
        assertTrue(Breakpoints.compact(640, 520));
        assertTrue(Breakpoints.compact(1200, 599));
        assertTrue(Breakpoints.compact(759, 800));
        assertFalse(Breakpoints.compact(1024, 720));
    }

    @Test
    void wideFrom960() {
        assertTrue(Breakpoints.wide(960));
        assertFalse(Breakpoints.wide(959));
    }
}

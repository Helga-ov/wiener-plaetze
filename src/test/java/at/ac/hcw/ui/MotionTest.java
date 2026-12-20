package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MotionTest {

    @Test
    void reducedWhenAnySourceAsks() {
        assertFalse(Motion.decide(false, false, null));
        assertFalse(Motion.decide(false, false, "false"));
        assertTrue(Motion.decide(true, false, null));
        assertTrue(Motion.decide(false, true, null));
        assertTrue(Motion.decide(false, false, "TRUE"));
    }
}

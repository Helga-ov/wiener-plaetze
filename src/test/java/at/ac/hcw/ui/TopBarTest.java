package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import javafx.scene.control.ButtonBase;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TopBarTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void wordmarkCallsHome() throws InterruptedException {
        AtomicInteger calls = new AtomicInteger();
        TopBar bar = FxTestSupport.onFx(() -> new TopBar("ADRESS-SCORE WIEN").withHome(calls::incrementAndGet));
        FxTestSupport.onFx(() -> {
            ((ButtonBase) bar.wordmarkNode()).fire();
            return null;
        });
        assertEquals(1, calls.get());
        assertTrue(bar.wordmarkNode().isFocusTraversable());
    }
}

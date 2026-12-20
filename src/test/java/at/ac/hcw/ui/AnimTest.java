package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.scene.control.Label;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AnimTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void laterCountUpWinsOverAnEarlierSlowerOne() throws InterruptedException {
        Label label = FxTestSupport.onFx(() -> {
            Label l = new Label();
            Anim.countUp(l, 0, 97, 400, 100);
            Anim.countUp(l, 97, 50, 200, 0);
            return l;
        });
        Thread.sleep(900);
        assertEquals("50", FxTestSupport.onFx(label::getText));
    }
}

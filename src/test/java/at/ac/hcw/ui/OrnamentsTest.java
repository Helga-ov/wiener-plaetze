package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertNull;

import javafx.scene.Node;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OrnamentsTest {

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
    }

    @Test
    void moserBandHasNoGoldRuleAsInMockup() throws InterruptedException {
        Node band = FxTestSupport.onFx(Ornaments::moserBand);
        assertNull(band.lookup(".moser-rule"));
    }
}

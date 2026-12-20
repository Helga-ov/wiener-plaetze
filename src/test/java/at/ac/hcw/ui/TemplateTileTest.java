package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.Test;

class TemplateTileTest {

    @Test
    void arrowsMoveToNeighbourAndWrap() {
        assertEquals(1, TemplateTile.neighbour(0, 4, KeyCode.RIGHT));
        assertEquals(1, TemplateTile.neighbour(0, 4, KeyCode.DOWN));
        assertEquals(3, TemplateTile.neighbour(0, 4, KeyCode.LEFT));
        assertEquals(0, TemplateTile.neighbour(3, 4, KeyCode.RIGHT));
        assertEquals(2, TemplateTile.neighbour(3, 4, KeyCode.UP));
        assertEquals(-1, TemplateTile.neighbour(2, 4, KeyCode.A));
    }
}

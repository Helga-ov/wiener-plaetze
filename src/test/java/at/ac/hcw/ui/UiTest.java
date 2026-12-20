package at.ac.hcw.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UiTest {

    @Test
    void slashBecomesALineBreakOpportunity() {
        assertEquals("Triester Straße/\u200BAnton-Baumgartner-Straße",
                Ui.breakable("Triester Straße/Anton-Baumgartner-Straße"));
        assertEquals("Karlsplatz", Ui.breakable("Karlsplatz"));
    }
}

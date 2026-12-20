package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TemplateTest {

    @Test
    void ausgewogenIsFirstAndEqual() {
        assertEquals(Template.AUSGEWOGEN, Template.values()[0]);
        assertEquals(Weights.equal(), Template.AUSGEWOGEN.weights());
        assertEquals("je 25 %", Template.AUSGEWOGEN.description());
    }
}

package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WeightsTest {

    private static int sum(Weights w) {
        int s = 0;
        for (Category c : Category.values()) {
            s += w.get(c);
        }
        return s;
    }

    @Test
    void defaultIs25PercentEach() {
        Weights w = Weights.equal();
        for (Category c : Category.values()) {
            assertEquals(25, w.get(c));
        }
    }

    @Test
    void ofRejectsSumOtherThan100() {
        assertThrows(IllegalArgumentException.class, () -> Weights.of(30, 30, 30, 30));
    }

    @Test
    void ofRejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> Weights.of(-10, 40, 40, 30));
    }

    @Test
    void raisingOneSliderLowersOthersProportionally() {
        Weights w = Weights.of(20, 40, 30, 10).with(Category.GRUEN, 60);
        assertEquals(60, w.get(Category.GRUEN));
        assertEquals(20, w.get(Category.KULTUR));
        assertEquals(15, w.get(Category.OEFFI));
        assertEquals(5, w.get(Category.SPIELEN));
    }

    @Test
    void sumStaysExactly100AfterRoundingForEveryValue() {
        for (int v = 0; v <= 100; v++) {
            assertEquals(100, sum(Weights.equal().with(Category.KULTUR, v)), "value " + v);
            assertEquals(100, sum(Weights.of(33, 33, 33, 1).with(Category.SPIELEN, v)), "value " + v);
        }
    }

    @Test
    void othersAtZeroShareRemainderEqually() {
        Weights w = Weights.of(100, 0, 0, 0).with(Category.GRUEN, 70);
        assertEquals(70, w.get(Category.GRUEN));
        assertEquals(100, sum(w));
        assertTrue(w.get(Category.KULTUR) >= 9 && w.get(Category.KULTUR) <= 11);
    }

    @Test
    void valuesOutsideRangeAreClamped() {
        assertEquals(100, Weights.equal().with(Category.OEFFI, 150).get(Category.OEFFI));
        assertEquals(0, Weights.equal().with(Category.OEFFI, -5).get(Category.OEFFI));
    }

    @Test
    void withDoesNotChangeOriginal() {
        Weights original = Weights.equal();
        original.with(Category.GRUEN, 90);
        assertEquals(25, original.get(Category.GRUEN));
    }
}

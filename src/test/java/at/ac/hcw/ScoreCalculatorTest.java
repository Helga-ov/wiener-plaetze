package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    private static final double LAT = 48.2;
    private static final double LON = 16.37;
    private static final double METER_LAT = 1.0 / 111_195;

    private static final Stop HOME = new Stop("1", "Heimat", LAT, LON);

    private static Place placeNorth(Category c, int meters) {
        return new Place("P" + meters, c, LAT + meters * METER_LAT, LON);
    }

    private static Stop stopNorth(String id, int meters) {
        return new Stop(id, "S" + id, LAT + meters * METER_LAT, LON);
    }

    @Test
    void categoryScoreIsLinearUpToTargetAndCappedAt100() {
        assertEquals(0, ScoreCalculator.categoryScore(0, 8));
        assertEquals(50, ScoreCalculator.categoryScore(4, 8));
        assertEquals(100, ScoreCalculator.categoryScore(8, 8));
        assertEquals(100, ScoreCalculator.categoryScore(20, 8));
    }

    @Test
    void totalMatchesMockupExampleKarlsplatz() {
        Map<Category, Integer> scores = new EnumMap<>(Category.class);
        scores.put(Category.GRUEN, 62);
        scores.put(Category.KULTUR, 90);
        scores.put(Category.OEFFI, 100);
        scores.put(Category.SPIELEN, 20);
        assertEquals(80, ScoreCalculator.totalScore(scores, Template.STUDENT.weights()));
    }

    @Test
    void countsOnlyPlacesInsideRadius() {
        ScoreCalculator calc = new ScoreCalculator(List.of(
                placeNorth(Category.GRUEN, 100),
                placeNorth(Category.GRUEN, 499),
                placeNorth(Category.GRUEN, 501),
                placeNorth(Category.KULTUR, 2000)), List.of(HOME));
        ScoreResult r = calc.calculate(HOME, Weights.equal());
        assertEquals(2, r.count(Category.GRUEN));
        assertEquals(0, r.count(Category.KULTUR));
    }

    @Test
    void selectedStopDoesNotCountAsOeffi() {
        ScoreCalculator calc = new ScoreCalculator(List.of(),
                List.of(HOME, stopNorth("2", 200), stopNorth("3", 900)));
        ScoreResult r = calc.calculate(HOME, Weights.equal());
        assertEquals(1, r.count(Category.OEFFI));
    }

    @Test
    void nothingInRadiusGivesScoreZeroAndIsEmpty() {
        ScoreCalculator calc = new ScoreCalculator(List.of(placeNorth(Category.GRUEN, 5000)),
                List.of(HOME, stopNorth("2", 5000)));
        ScoreResult r = calc.calculate(HOME, Weights.equal());
        assertEquals(0, r.total());
        assertTrue(r.isEmpty());
        for (Category c : Category.values()) {
            assertEquals(0, r.score(c));
        }
    }

    @Test
    void sameInputAlwaysGivesSameScore() {
        ScoreCalculator calc = new ScoreCalculator(List.of(placeNorth(Category.GRUEN, 100),
                placeNorth(Category.SPIELEN, 300)), List.of(HOME, stopNorth("2", 250)));
        Weights w = Template.FAMILIE.weights();
        assertEquals(calc.calculate(HOME, w), calc.calculate(HOME, w));
    }

    @Test
    void totalIsBetween0And100AndUsesWeights() {
        ScoreCalculator calc = new ScoreCalculator(List.of(
                placeNorth(Category.GRUEN, 10), placeNorth(Category.GRUEN, 20),
                placeNorth(Category.GRUEN, 30), placeNorth(Category.GRUEN, 40),
                placeNorth(Category.GRUEN, 50), placeNorth(Category.GRUEN, 60),
                placeNorth(Category.GRUEN, 70), placeNorth(Category.GRUEN, 80)), List.of(HOME));
        ScoreResult onlyGreen = calc.calculate(HOME, Weights.of(100, 0, 0, 0));
        ScoreResult noGreen = calc.calculate(HOME, Weights.of(0, 50, 25, 25));
        assertEquals(100, onlyGreen.total());
        assertEquals(0, noGreen.total());
        assertFalse(onlyGreen.isEmpty());
    }

    @Test
    void largerRadiusFindsMore() {
        ScoreCalculator calc = new ScoreCalculator(List.of(placeNorth(Category.KULTUR, 700)), List.of(HOME));
        assertEquals(0, calc.calculate(HOME, Weights.equal(), 500).count(Category.KULTUR));
        assertEquals(1, calc.calculate(HOME, Weights.equal(), 1000).count(Category.KULTUR));
    }

    @Test
    void invalidRadiusIsRejected() {
        ScoreCalculator calc = new ScoreCalculator(List.of(), List.of(HOME));
        assertThrows(IllegalArgumentException.class, () -> calc.calculate(HOME, Weights.equal(), 0));
    }
}

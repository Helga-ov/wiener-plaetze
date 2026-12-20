package at.ac.hcw;

import static at.ac.hcw.Category.GRUEN;
import static at.ac.hcw.Category.KULTUR;
import static at.ac.hcw.Category.OEFFI;
import static at.ac.hcw.Category.SPIELEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ResultPresentationTest {

    private static final Texts DE = Texts.of(Locale.GERMAN);
    private static final Stop STOP = new Stop("1", "Karlsplatz", 48.2, 16.37);

    private static ScoreResult result(Map<Category, Integer> counts, Weights w) {
        Map<Category, Integer> scores = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            scores.put(c, ScoreCalculator.categoryScore(counts.get(c), c.targetCount()));
        }
        return new ScoreResult(STOP, 500, ScoreCalculator.totalScore(scores, w), scores, counts);
    }

    private static ScoreResult karlsplatz(Weights w) {
        return result(Map.of(GRUEN, 8, KULTUR, 46, OEFFI, 12, SPIELEN, 4), w);
    }

    private static int pointSum(ResultPresentation p) {
        return p.rows().stream().mapToInt(ResultPresentation.Row::points).sum();
    }

    @Test
    void karlsplatzStudent() {
        Weights w = Template.STUDENT.weights();
        ResultPresentation p = ResultPresentation.of(karlsplatz(w), w, Template.STUDENT, DE);
        assertEquals("Sehr gut für Student:innen", p.ratingText());
        assertEquals(List.of(KULTUR, OEFFI, GRUEN, SPIELEN), p.rows().stream().map(ResultPresentation.Row::category).toList());
        assertEquals(97, karlsplatz(w).total());
        assertEquals(97, pointSum(p));
        assertEquals("100 % · 46 Orte · Gewicht 40 % → 40 Pkt", p.rows().get(0).label());
        assertEquals("67 % · 4 Spielplätze · Gewicht 10 % → 7 Pkt", p.rows().get(3).label());
        assertTrue(p.zeros().isEmpty());
        assertEquals("Stark: Grün, Kultur & Lernen, Öffi.", p.why().get(0));
        assertEquals("Keine Kategorie liegt unter 40 %.", p.why().get(1));
        assertEquals("Für Student:innen zählt Kultur & Lernen mit 40 % am stärksten.", p.why().get(2));
    }

    @Test
    void ausgewogenHasNoAudience() {
        Weights w = Weights.equal();
        ResultPresentation p = ResultPresentation.of(karlsplatz(w), w, Template.AUSGEWOGEN, DE);
        assertEquals("Sehr gut", p.ratingText());
        assertEquals("Für deine Gewichtung zählt Grün mit 25 % am stärksten.", p.why().get(2));
    }

    @Test
    void ratingWordIsSeparate() {
        Weights w = Template.STUDENT.weights();
        ResultPresentation p = ResultPresentation.of(karlsplatz(w), w, Template.STUDENT, DE);
        assertEquals("Sehr gut", p.ratingWord());
        assertEquals("Sehr gut für Student:innen", p.ratingText());
    }

    @Test
    void emptyResultHasNoRatingWord() {
        Weights w = Template.FAMILIE.weights();
        ScoreResult r = result(Map.of(GRUEN, 0, KULTUR, 0, OEFFI, 0, SPIELEN, 0), w);
        ResultPresentation p = ResultPresentation.of(r, w, Template.FAMILIE, DE);
        assertEquals("", p.ratingWord());
        assertEquals("Keine Einrichtungen im Umkreis", p.ratingText());
    }

    @Test
    void emptyStopExplainsZero() {
        Weights w = Template.FAMILIE.weights();
        ScoreResult r = result(Map.of(GRUEN, 0, KULTUR, 0, OEFFI, 0, SPIELEN, 0), w);
        ResultPresentation p = ResultPresentation.of(r, w, Template.FAMILIE, DE);
        assertEquals("Keine Einrichtungen im Umkreis", p.ratingText());
        assertTrue(p.rows().isEmpty());
        assertEquals(List.of(Category.values()), p.zeros());
        assertEquals(List.of(DE.get("why.empty1"), DE.get("why.empty2")), p.why());
    }

    @Test
    void totalZeroWithPlacesIsKaumNotEmpty() {
        Weights w = Weights.of(0, 0, 0, 100);
        ScoreResult r = result(Map.of(GRUEN, 3, KULTUR, 0, OEFFI, 2, SPIELEN, 0), w);
        assertEquals(0, r.total());
        ResultPresentation p = ResultPresentation.of(r, w, null, DE);
        assertEquals("Kaum", p.ratingText());
        assertEquals(List.of(KULTUR, SPIELEN), p.zeros());
    }

    @Test
    void zeroWeightRowStaysAndPointsStillSum() {
        Weights w = Weights.of(0, 50, 50, 0);
        ResultPresentation p = ResultPresentation.of(karlsplatz(w), w, null, DE);
        assertEquals(4, p.rows().size());
        assertTrue(p.rows().stream().filter(x -> x.weight() == 0)
                .allMatch(x -> x.points() == 0 && x.label().endsWith("Gewicht 0 % · zählt nicht")));
        assertEquals(karlsplatz(w).total(), pointSum(p));
    }

    @Test
    void pointsAlwaysSumToTotal() {
        for (int g = 0; g <= 100; g += 7) {
            Weights w = Weights.of(g, 100 - g, 0, 0);
            ScoreResult r = result(Map.of(GRUEN, 5, KULTUR, 3, OEFFI, 0, SPIELEN, 1), w);
            assertEquals(r.total(), pointSum(ResultPresentation.of(r, w, null, DE)), "g=" + g);
        }
        for (int s = 0; s <= 100; s += 13) {
            Weights w = Weights.of(25, 25, 25, 25).with(SPIELEN, s);
            ScoreResult r = result(Map.of(GRUEN, 1, KULTUR, 2, OEFFI, 3, SPIELEN, 1), w);
            assertEquals(r.total(), pointSum(ResultPresentation.of(r, w, null, DE)), "s=" + s);
        }
    }

    @Test
    void ratingThresholds() {
        assertEquals(Rating.SEHR_GUT, Rating.of(80));
        assertEquals(Rating.GUT, Rating.of(79));
        assertEquals(Rating.GUT, Rating.of(60));
        assertEquals(Rating.MITTEL, Rating.of(40));
        assertEquals(Rating.WENIG, Rating.of(20));
        assertEquals(Rating.KAUM, Rating.of(19));
        assertEquals(Rating.KAUM, Rating.of(0));
    }

    @Test
    void everyRatingHasItsText() {
        for (Rating r : Rating.values()) {
            assertTrue(Texts.keys(Locale.GERMAN).contains("rating." + r), r.name());
        }
    }
}

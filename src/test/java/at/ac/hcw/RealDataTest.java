package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RealDataTest {

    private static Model model;

    @BeforeAll
    static void load() throws IOException {
        assumeTrue(Files.isDirectory(Controller.DATA_DIR), "Ordner data/ fehlt – Test übersprungen");
        model = new Model();
        model.load(Controller.DATA_DIR);
    }

    private static Stop stop(String name) {
        return model.search().search(name).stream().filter(s -> s.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void loadsAllViennaStops() {
        assertEquals(1935, model.stops().size());
        assertEquals("2026-12-07", model.dataVersion());
    }

    @Test
    void karlsplatzIsFoundAndTypoGetsSuggestion() {
        assertFalse(model.search().search("Karl").isEmpty());
        assertEquals("Karlsplatz", model.search().similar("Karlplatzz").get(0).name());
    }

    @Test
    void testPlacesHaveScoresBetween0And100() {
        for (String name : List.of("Karlsplatz", "Stephansplatz", "Praterstern", "Schwedenplatz", "Westbahnhof")) {
            for (Template t : Template.values()) {
                ScoreResult r = model.calculator().calculate(stop(name), t.weights());
                assertTrue(r.total() >= 0 && r.total() <= 100);
                System.out.printf("%-14s %-15s total=%3d  %s  counts=%s%n", name, t.label(), r.total(),
                        r.scores(), r.counts());
            }
        }
    }

    @Test
    void someStopsReallyHaveNothingNearby() {
        long empty = model.stops().stream()
                .filter(s -> model.calculator().calculate(s, Weights.equal()).isEmpty())
                .count();
        assertEquals(24, empty);
    }
}

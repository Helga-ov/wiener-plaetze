package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class StopSearchTest {

    private static final List<Stop> STOPS = List.of(
            new Stop("1", "Karlsplatz", 48.2, 16.37),
            new Stop("2", "Karlsgasse", 48.2, 16.37),
            new Stop("3", "Oper, Karlsplatz U", 48.2, 16.37),
            new Stop("4", "Döblinger Hauptstraße", 48.2, 16.37),
            new Stop("5", "Stephansplatz", 48.2, 16.37));

    private final StopSearch search = new StopSearch(STOPS);

    private static List<String> names(List<Stop> stops) {
        return stops.stream().map(Stop::name).toList();
    }

    @Test
    void lessThanTwoCharactersGivesNoResults() {
        assertTrue(search.search("K").isEmpty());
        assertTrue(search.search("").isEmpty());
        assertTrue(search.search(null).isEmpty());
    }

    @Test
    void typingKarlShowsAllMatchesStartingWithPrefixFirst() {
        assertEquals(List.of("Karlsgasse", "Karlsplatz", "Oper, Karlsplatz U"), names(search.search("Karl")));
    }

    @Test
    void searchIgnoresCaseAndUmlauts() {
        assertEquals(List.of("Döblinger Hauptstraße"), names(search.search("doebl")));
        assertEquals(List.of("Döblinger Hauptstraße"), names(search.search("DÖBL")));
        assertEquals(List.of("Döblinger Hauptstraße"), names(search.search("dobl")));
        assertEquals(List.of("Döblinger Hauptstraße"), names(search.search("hauptstrasse")));
    }

    @Test
    void atMostTenResults() {
        List<Stop> many = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            many.add(new Stop(String.valueOf(i), "Gasse " + i, 48.2, 16.37));
        }
        assertEquals(StopSearch.MAX_RESULTS, new StopSearch(many).search("gasse").size());
    }

    @Test
    void typoGivesNoHitsButSimilarSuggestion() {
        assertTrue(search.search("Karlplatzz").isEmpty());
        assertEquals("Karlsplatz", search.similar("Karlplatzz").get(0).name());
    }

    @Test
    void similarReturnsAtMostThreeAndNothingForNonsense() {
        assertTrue(search.similar("Karlplatzz").size() <= StopSearch.MAX_SUGGESTIONS);
        assertTrue(search.similar("xyzxyzxyz").isEmpty());
    }
}

package at.ac.hcw;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class StopSearch {

    public static final int MIN_CHARS = 2;
    public static final int MAX_RESULTS = 10;
    public static final int MAX_SUGGESTIONS = 3;

    private final List<Stop> stops;

    public StopSearch(List<Stop> stops) {
        this.stops = stops.stream().sorted(Comparator.comparing(Stop::name)).toList();
    }

    public List<Stop> search(String query) {
        if (query == null || query.trim().length() < MIN_CHARS) {
            return List.of();
        }
        String q = normalize(query.trim());
        return stops.stream()
                .filter(s -> normalize(s.name()).contains(q))
                .sorted(Comparator.comparing((Stop s) -> !normalize(s.name()).startsWith(q)))
                .limit(MAX_RESULTS)
                .toList();
    }

    public List<Stop> similar(String query) {
        if (query == null || query.trim().length() < MIN_CHARS) {
            return List.of();
        }
        String q = normalize(query.trim());
        int maxDistance = Math.max(2, q.length() / 4);
        return stops.stream()
                .filter(s -> levenshtein(q, normalize(s.name())) <= maxDistance)
                .sorted(Comparator.comparingInt((Stop s) -> levenshtein(q, normalize(s.name()))))
                .limit(MAX_SUGGESTIONS)
                .toList();
    }

    static String normalize(String text) {
        String lower = text.toLowerCase(Locale.ROOT).replace("ß", "ss");
        String noMarks = Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noMarks.replace("ae", "a").replace("oe", "o").replace("ue", "u");
    }

    static int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[b.length()];
    }
}

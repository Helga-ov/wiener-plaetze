package at.ac.hcw;

import java.util.Map;

public record ScoreResult(Stop stop, int radiusMeters, int total,
        Map<Category, Integer> scores, Map<Category, Integer> counts) {

    public ScoreResult {
        scores = Map.copyOf(scores);
        counts = Map.copyOf(counts);
    }

    public int score(Category category) {
        return scores.get(category);
    }

    public int count(Category category) {
        return counts.get(category);
    }

    public boolean isEmpty() {
        return counts.values().stream().allMatch(c -> c == 0);
    }
}

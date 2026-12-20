package at.ac.hcw;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class ScoreCalculator {

    public static final int DEFAULT_RADIUS_M = 500;

    private static final Logger LOG = Logger.getLogger(ScoreCalculator.class.getName());

    private final List<Place> places;
    private final List<Stop> stops;

    public ScoreCalculator(List<Place> places, List<Stop> stops) {
        this.places = List.copyOf(places);
        this.stops = List.copyOf(stops);
    }

    public ScoreResult calculate(Stop stop, Weights weights) {
        return calculate(stop, weights, DEFAULT_RADIUS_M);
    }

    public ScoreResult calculate(Stop stop, Weights weights, int radiusMeters) {
        Objects.requireNonNull(stop, "stop");
        Objects.requireNonNull(weights, "weights");
        if (radiusMeters <= 0) {
            throw new IllegalArgumentException("Radius muss größer als 0 sein");
        }

        Map<Category, Integer> counts = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            counts.put(c, 0);
        }
        for (Place p : places) {
            if (Geo.distanceMeters(stop.lat(), stop.lon(), p.lat(), p.lon()) <= radiusMeters) {
                counts.merge(p.category(), 1, Integer::sum);
            }
        }
        for (Stop other : stops) {
            if (!other.id().equals(stop.id())
                    && Geo.distanceMeters(stop.lat(), stop.lon(), other.lat(), other.lon()) <= radiusMeters) {
                counts.merge(Category.OEFFI, 1, Integer::sum);
            }
        }

        Map<Category, Integer> scores = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            scores.put(c, categoryScore(counts.get(c), c.targetCount()));
        }
        int total = totalScore(scores, weights);
        LOG.info(() -> "Score berechnet: " + stop.name() + ", Radius " + radiusMeters + " m, Gewichte "
                + weights + ", Ergebnis " + total);
        return new ScoreResult(stop, radiusMeters, total, scores, counts);
    }

    static int categoryScore(int count, int targetCount) {
        return (int) Math.min(100, Math.round(100.0 * count / targetCount));
    }

    static int totalScore(Map<Category, Integer> scores, Weights weights) {
        double sum = 0;
        for (Category c : Category.values()) {
            sum += weights.get(c) * scores.get(c);
        }
        return (int) Math.round(sum / 100.0);
    }
}

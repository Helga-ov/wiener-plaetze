package at.ac.hcw;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record ResultPresentation(String ratingText, String ratingWord, List<Row> rows, List<Category> zeros, List<String> why) {

    static final int STRONG = 80;
    static final int WEAK = 40;

    public record Row(Category category, int score, int count, int weight, int points, String label) {
    }

    public ResultPresentation {
        rows = List.copyOf(rows);
        zeros = List.copyOf(zeros);
        why = List.copyOf(why);
    }

    public static ResultPresentation of(ScoreResult result, Weights weights, Template active, Texts texts) {
        String audience = active == null ? "" : texts.audience(active);
        return new ResultPresentation(
                ratingText(result, audience, texts),
                result.isEmpty() ? "" : texts.get("rating." + Rating.of(result.total()).name()),
                rows(result, weights, texts),
                zeros(result),
                why(result, weights, audience, texts));
    }

    private static String ratingText(ScoreResult result, String audience, Texts texts) {
        if (result.isEmpty()) {
            return texts.get("rating.empty");
        }
        String word = texts.get("rating." + Rating.of(result.total()).name());
        return audience.isEmpty() ? word : texts.get("rating.for", word, audience);
    }

    private static List<Row> rows(ScoreResult result, Weights weights, Texts texts) {
        Map<Category, Integer> points = points(result, weights);
        return present(result)
                .sorted(Comparator.comparingInt((Category c) -> result.score(c)).reversed()
                        .thenComparing(Comparator.comparingInt((Category c) -> weights.get(c)).reversed())
                        .thenComparingInt(Category::ordinal))
                .map(c -> row(c, result, weights.get(c), points.get(c), texts))
                .toList();
    }

    private static Row row(Category c, ScoreResult result, int weight, int points, Texts texts) {
        String count = texts.count(c, result.count(c));
        String label = weight == 0
                ? texts.get("bar.notCounted", result.score(c), count)
                : texts.get("bar.label", result.score(c), count, weight, points);
        return new Row(c, result.score(c), result.count(c), weight, points, label);
    }

    private static Stream<Category> present(ScoreResult result) {
        return Arrays.stream(Category.values()).filter(c -> result.count(c) > 0);
    }

    private static List<Category> zeros(ScoreResult result) {
        return Arrays.stream(Category.values()).filter(c -> result.count(c) == 0).toList();
    }

    static Map<Category, Integer> points(ScoreResult result, Weights weights) {
        Map<Category, Integer> points = new EnumMap<>(Category.class);
        Map<Category, Double> remainder = new EnumMap<>(Category.class);
        int sum = 0;
        for (Category c : Category.values()) {
            double exact = result.count(c) == 0 ? 0 : weights.get(c) * result.score(c) / 100.0;
            int floor = (int) Math.floor(exact);
            points.put(c, floor);
            remainder.put(c, exact - floor);
            sum += floor;
        }
        List<Category> order = new ArrayList<>(present(result).toList());
        order.sort(Comparator.comparingDouble((Category c) -> remainder.get(c)).reversed()
                .thenComparingInt(Category::ordinal));
        for (int i = 0; i < result.total() - sum && i < order.size(); i++) {
            points.merge(order.get(i), 1, Integer::sum);
        }
        return points;
    }

    private static List<String> why(ScoreResult result, Weights weights, String audience, Texts texts) {
        if (result.isEmpty()) {
            return List.of(texts.get("why.empty1"), texts.get("why.empty2"));
        }
        String strong = names(result, texts, true);
        String weak = names(result, texts, false);
        Category heaviest = Arrays.stream(Category.values())
                .max(Comparator.comparingInt((Category c) -> weights.get(c))
                        .thenComparing(Comparator.comparingInt(Category::ordinal).reversed()))
                .orElseThrow();
        return List.of(
                strong.isEmpty() ? texts.get("why.noStrong") : texts.get("why.strong", strong),
                weak.isEmpty() ? texts.get("why.noWeak") : texts.get("why.weak", weak),
                texts.get("why.weight", audience.isEmpty() ? texts.get("why.ownWeighting") : audience,
                        texts.category(heaviest), weights.get(heaviest)));
    }

    private static String names(ScoreResult result, Texts texts, boolean strong) {
        return Arrays.stream(Category.values())
                .filter(c -> strong ? result.score(c) >= STRONG : result.score(c) < WEAK)
                .map(texts::category)
                .collect(Collectors.joining(", "));
    }
}

package at.ac.hcw;

import java.util.EnumMap;
import java.util.Map;

public final class Weights {

    private final EnumMap<Category, Integer> percent;

    private Weights(EnumMap<Category, Integer> percent) {
        this.percent = percent;
    }

    public static Weights equal() {
        Category[] all = Category.values();
        EnumMap<Category, Integer> map = new EnumMap<>(Category.class);
        for (int i = 0; i < all.length; i++) {
            map.put(all[i], 100 / all.length + (i < 100 % all.length ? 1 : 0));
        }
        return new Weights(map);
    }

    public static Weights of(int gruen, int kultur, int oeffi, int spielen) {
        if (gruen < 0 || kultur < 0 || oeffi < 0 || spielen < 0) {
            throw new IllegalArgumentException("Gewichte dürfen nicht negativ sein");
        }
        if (gruen + kultur + oeffi + spielen != 100) {
            throw new IllegalArgumentException("Summe der Gewichte muss 100 sein");
        }
        EnumMap<Category, Integer> map = new EnumMap<>(Category.class);
        map.put(Category.GRUEN, gruen);
        map.put(Category.KULTUR, kultur);
        map.put(Category.OEFFI, oeffi);
        map.put(Category.SPIELEN, spielen);
        return new Weights(map);
    }

    public int get(Category category) {
        return percent.get(category);
    }

    public Weights with(Category changed, int value) {
        int clamped = Math.max(0, Math.min(100, value));
        int remaining = 100 - clamped;
        int othersSum = 100 - percent.get(changed);
        int others = Category.values().length - 1;

        EnumMap<Category, Integer> map = new EnumMap<>(Category.class);
        map.put(changed, clamped);
        int assigned = 0;
        Category largest = null;
        for (Category c : Category.values()) {
            if (c == changed) {
                continue;
            }
            int v = othersSum == 0
                    ? remaining / others
                    : (int) Math.round((double) percent.get(c) * remaining / othersSum);
            map.put(c, v);
            assigned += v;
            if (largest == null || v > map.get(largest)) {
                largest = c;
            }
        }
        map.put(largest, map.get(largest) + remaining - assigned);
        return new Weights(map);
    }

    public Map<Category, Integer> asMap() {
        return Map.copyOf(percent);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Weights other && percent.equals(other.percent);
    }

    @Override
    public int hashCode() {
        return percent.hashCode();
    }

    @Override
    public String toString() {
        return percent.toString();
    }
}

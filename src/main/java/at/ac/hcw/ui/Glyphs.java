package at.ac.hcw.ui;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import at.ac.hcw.Category;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Scale;

public final class Glyphs {

    public static final double BASE = 16;

    private static final Map<Category, String> OUTLINES = new EnumMap<>(Map.of(
            Category.GRUEN, "M8 1C4 5 3 9 5 12c1 1 2 2 3 2s2-1 3-2c2-3 1-7-3-11zM8 6v9",
            Category.KULTUR, "M2 3h5c1 0 1 1 1 1v10s0-1-1-1H2zM14 3H9c-1 0-1 1-1 1v10s0-1 1-1h5z",
            Category.OEFFI, "M4 2h8c1 0 2 1 2 2v7c0 1-1 2-2 2H4c-1 0-2-1-2-2V4c0-1 1-2 2-2zM2 8h12M5 13l-2 2M11 13l2 2"));

    private static final String SPIELEN_TORSO = "M7.9 5.3L6.9 9.4";
    private static final String SPIELEN_LIMBS =
            "M7.7 6.1L9.8 7.0L11.6 7.8M7.6 6.3L5.9 7.5L4.1 8.5M6.9 9.4L5.0 12.3L2.1 12.6M6.9 9.4L9.1 11.8L9.3 14.5";
    private static final String CHECK = "M3 8.5l3 3 7-7";
    private static final String CROSS = "M4 4l8 8M12 4l-8 8";
    private static final String SEARCH = "M7 2a5 5 0 1 0 0 10a5 5 0 1 0 0-10zM10.5 10.5L14 14";

    private Glyphs() {
    }

    public static String cssName(Category category) {
        return category.name().toLowerCase(Locale.ROOT);
    }

    public static Node of(Category category) {
        return of(category, BASE);
    }

    public static Node of(Category category, double size) {
        String css = "glyph-" + cssName(category);
        if (category == Category.SPIELEN) {
            Circle head = new Circle(8.4, 2.6, 1.85);
            Circle ball = new Circle(13.2, 13.8, 1.75);
            head.getStyleClass().add("glyph-spielen-dot");
            ball.getStyleClass().add("glyph-spielen-dot");
            return group(size, path(SPIELEN_TORSO, css, "glyph-spielen-torso"),
                    path(SPIELEN_LIMBS, css, "glyph-spielen-limbs"), head, ball);
        }
        return group(size, path(OUTLINES.get(category), css));
    }

    public static Node check() {
        return group(BASE, path(CHECK, "glyph-ui"));
    }

    public static Node cross() {
        return group(BASE, path(CROSS, "glyph-error"));
    }

    public static Node search() {
        return group(BASE, path(SEARCH, "glyph-ui"));
    }

    private static SVGPath path(String content, String... classes) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.getStyleClass().add("glyph");
        path.getStyleClass().addAll(classes);
        return path;
    }

    private static Group group(double size, Shape... shapes) {
        Rectangle frame = new Rectangle(BASE, BASE);
        frame.getStyleClass().add("glyph-frame");
        Group group = new Group(frame);
        group.getChildren().addAll(shapes);
        double factor = size / BASE;
        group.getChildren().forEach(child -> child.getTransforms().add(new Scale(factor, factor, 0, 0)));
        return group;
    }
}

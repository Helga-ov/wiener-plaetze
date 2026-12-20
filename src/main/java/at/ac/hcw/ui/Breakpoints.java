package at.ac.hcw.ui;

import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.layout.Region;

public final class Breakpoints {

    static final double COMPACT_WIDTH = 760;
    static final double COMPACT_HEIGHT = 600;
    static final double WIDE_WIDTH = 960;

    private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");
    private static final PseudoClass WIDE = PseudoClass.getPseudoClass("wide");

    private Breakpoints() {
    }

    public static boolean compact(double width, double height) {
        return width < COMPACT_WIDTH || height < COMPACT_HEIGHT;
    }

    public static boolean wide(double width) {
        return width >= WIDE_WIDTH;
    }

    public static void bind(Scene scene, Region root) {
        Runnable update = () -> {
            root.pseudoClassStateChanged(COMPACT, compact(scene.getWidth(), scene.getHeight()));
            root.pseudoClassStateChanged(WIDE, wide(scene.getWidth()));
        };
        scene.widthProperty().addListener(o -> update.run());
        scene.heightProperty().addListener(o -> update.run());
        update.run();
    }

    public static boolean isWide(Region root) {
        return root.getPseudoClassStates().contains(WIDE);
    }
}

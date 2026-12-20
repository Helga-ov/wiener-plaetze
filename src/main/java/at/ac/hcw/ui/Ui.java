package at.ac.hcw.ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public final class Ui {

    private Ui() {
    }

    public static Label text(String text, String... styleClasses) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    static final String ZERO_WIDTH_SPACE = "\u200B";

    public static String breakable(String name) {
        return name.replace("/", "/" + ZERO_WIDTH_SPACE);
    }

    public static Label line(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static Button primary(String text, Runnable action) {
        return button(text, action, "btn-primary");
    }

    public static Button secondary(String text, Runnable action) {
        return button(text, action, "btn-secondary");
    }

    public static Button link(String text, Runnable action) {
        return button(text, action, "btn-text");
    }

    private static Button button(String text, Runnable action, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static HBox row(double spacing, Node... children) {
        HBox row = new HBox(spacing, children);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return row;
    }
}

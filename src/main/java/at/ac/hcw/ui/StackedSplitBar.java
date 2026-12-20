package at.ac.hcw.ui;

import java.util.EnumMap;
import java.util.Map;

import at.ac.hcw.Category;
import at.ac.hcw.Texts;
import at.ac.hcw.Weights;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public final class StackedSplitBar extends Pane {

    static final double HEIGHT = 28;
    static final double LABEL_MIN_SHARE = 0.12;

    private final Map<Category, StackPane> segments = new EnumMap<>(Category.class);
    private final Map<Category, Label> labels = new EnumMap<>(Category.class);
    private final Map<Category, DoubleProperty> shares = new EnumMap<>(Category.class);
    private final Texts texts;
    private Timeline timeline;

    public StackedSplitBar(Texts texts, Weights initial) {
        this.texts = texts;
        getStyleClass().add("split-bar");
        setMinHeight(HEIGHT);
        setPrefHeight(HEIGHT);
        for (Category c : Category.values()) {
            Label label = new Label();
            StackPane segment = new StackPane(label);
            segment.getStyleClass().addAll("split-segment", "tint-" + Glyphs.cssName(c));
            DoubleProperty share = new SimpleDoubleProperty(initial.get(c) / 100.0);
            share.addListener(o -> requestLayout());
            segments.put(c, segment);
            labels.put(c, label);
            shares.put(c, share);
            getChildren().add(segment);
        }
        updateLabels(initial);
    }

    public void update(Weights weights) {
        if (timeline != null) {
            timeline.stop();
        }
        updateLabels(weights);
        if (Motion.reduced()) {
            shares.forEach((c, share) -> share.set(weights.get(c) / 100.0));
            return;
        }
        KeyValue[] values = shares.entrySet().stream()
                .map(e -> new KeyValue(e.getValue(), weights.get(e.getKey()) / 100.0, Anim.STANDARD))
                .toArray(KeyValue[]::new);
        timeline = new Timeline(new KeyFrame(Duration.millis(200), values));
        timeline.play();
    }

    private void updateLabels(Weights weights) {
        StringBuilder accessible = new StringBuilder();
        for (Category c : Category.values()) {
            int value = weights.get(c);
            String text = texts.get("category." + c.name() + ".short") + " " + value;
            labels.get(c).setText(value / 100.0 >= LABEL_MIN_SHARE ? text : "");
            accessible.append(text).append(" %, ");
        }
        setAccessibleText(accessible.toString());
    }

    @Override
    protected void layoutChildren() {
        double x = 0;
        double width = getWidth();
        for (Category c : Category.values()) {
            double w = width * shares.get(c).get();
            segments.get(c).resizeRelocate(x, 0, w, getHeight());
            x += w;
        }
    }
}

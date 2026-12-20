package at.ac.hcw.ui;

import java.util.EnumMap;
import java.util.Map;

import at.ac.hcw.Category;
import at.ac.hcw.Controller;
import at.ac.hcw.Weights;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.util.Duration;

public final class WeightPanel extends GridPane {

    static final double MORPH_MILLIS = 320;

    private final Controller controller;
    private final Runnable afterChange;
    private final Map<Category, Slider> sliders = new EnumMap<>(Category.class);
    private final Map<Category, Label> values = new EnumMap<>(Category.class);
    private boolean updating;
    private Timeline morph;

    public WeightPanel(Controller controller, Runnable afterChange) {
        this.controller = controller;
        this.afterChange = afterChange;
        getStyleClass().add("weight-panel");
        setHgap(16);
        setVgap(14);
        ColumnConstraints label = new ColumnConstraints(170);
        ColumnConstraints slider = new ColumnConstraints();
        slider.setHgrow(Priority.ALWAYS);
        ColumnConstraints value = new ColumnConstraints(60);
        value.setHalignment(javafx.geometry.HPos.RIGHT);
        getColumnConstraints().addAll(label, slider, value);
        int row = 0;
        for (Category c : Category.values()) {
            FilledSlider filled = new FilledSlider(c, controller.weights().get(c));
            Slider s = filled.slider();
            s.setAccessibleText(controller.texts().category(c));
            Label name = Ui.text(controller.texts().category(c), "type-label");
            name.setGraphic(Glyphs.of(c));
            name.setGraphicTextGap(8);
            Label v = Ui.text("", "type-label", "value-strong");
            sliders.put(c, s);
            values.put(c, v);
            s.valueProperty().addListener((o, old, now) -> onSlider(c, now.doubleValue()));
            addRow(row++, name, filled, v);
        }
        showValues(controller.weights());
    }

    private void onSlider(Category category, double value) {
        if (updating || (morph != null && morph.getStatus() == Animation.Status.RUNNING)) {
            return;
        }
        int rounded = (int) Math.round(value);
        if (rounded == controller.weights().get(category)) {
            return;
        }
        controller.changeWeight(category, rounded);
        sync(false);
    }

    public void sync(boolean animate) {
        Weights weights = controller.weights();
        showValues(weights);
        if (morph != null) {
            morph.stop();
        }
        if (animate && !Motion.reduced()) {
            KeyValue[] targets = sliders.entrySet().stream()
                    .map(e -> new KeyValue(e.getValue().valueProperty(), weights.get(e.getKey()), Anim.STANDARD))
                    .toArray(KeyValue[]::new);
            morph = new Timeline(new KeyFrame(Duration.millis(MORPH_MILLIS), targets));
            morph.play();
        } else {
            updating = true;
            sliders.forEach((c, s) -> s.setValue(weights.get(c)));
            updating = false;
        }
        afterChange.run();
    }

    private void showValues(Weights weights) {
        values.forEach((c, label) -> label.setText(weights.get(c) + " %"));
    }
}

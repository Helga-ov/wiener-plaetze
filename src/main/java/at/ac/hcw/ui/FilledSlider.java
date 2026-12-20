package at.ac.hcw.ui;

import at.ac.hcw.Category;
import javafx.geometry.Pos;
import javafx.scene.control.Slider;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public final class FilledSlider extends StackPane {

    private final Region rail = new Region();
    private final Region fill = new Region();
    private final Slider slider;

    public FilledSlider(Category category, double value) {
        getStyleClass().add("filled-slider");
        rail.getStyleClass().add("slider-rail");
        fill.getStyleClass().addAll("slider-fill", "cat-" + Glyphs.cssName(category));
        rail.setManaged(false);
        fill.setManaged(false);
        slider = new Slider(0, 100, value);
        slider.getStyleClass().add("slider-" + Glyphs.cssName(category));
        setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(rail, fill, slider);
        slider.valueProperty().addListener((o, old, now) -> requestLayout());
    }

    public Slider slider() {
        return slider;
    }

    double fillFraction() {
        return (slider.getValue() - slider.getMin()) / (slider.getMax() - slider.getMin());
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        double height = rail.prefHeight(-1);
        double thumb = 20;
        double x = thumb / 2;
        double width = Math.max(0, getWidth() - thumb);
        double y = (getHeight() - height) / 2;
        rail.resizeRelocate(x, y, width, height);
        fill.resizeRelocate(x, y, width * fillFraction(), height);
    }
}

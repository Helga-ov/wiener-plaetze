package at.ac.hcw.ui;

import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public final class CategoryBar extends GridPane {

    static final double LABEL_WIDTH = 170;

    private final Region fill = new Region();
    private final Label value = Ui.text("", "bar-value");
    private final Texts texts;
    private double share;

    public CategoryBar(Row row, Texts texts) {
        this.texts = texts;
        getStyleClass().add("category-bar");
        setFocusTraversable(true);
        setHgap(14);
        setVgap(4);
        ColumnConstraints label = new ColumnConstraints(LABEL_WIDTH);
        ColumnConstraints track = new ColumnConstraints();
        track.setHgrow(Priority.ALWAYS);
        track.setMinWidth(120);
        getColumnConstraints().addAll(label, track);
        Label name = Ui.text(texts.category(row.category()), "type-label");
        name.setGraphic(Glyphs.of(row.category()));
        name.setGraphicTextGap(8);
        fill.getStyleClass().addAll("bar-fill", "cat-" + Glyphs.cssName(row.category()));
        Pane trackPane = new Pane(fill) {
            @Override
            protected void layoutChildren() {
                fill.resizeRelocate(0, 0, getWidth() * share, getHeight());
            }
        };
        StackPane trackBox = new StackPane(trackPane);
        trackBox.getStyleClass().add("bar-track");
        add(name, 0, 0);
        add(trackBox, 1, 0);
        add(value, 1, 1);
        update(row);
        Anim.growIn(fill, 0);
    }

    public void update(Row row) {
        share = row.score() / 100.0;
        fill.getStyleClass().remove("not-counted");
        if (row.weight() == 0) {
            fill.getStyleClass().add("not-counted");
        }
        value.setText(row.label());
        setAccessibleText(texts.get("a11y.bar", texts.category(row.category()), row.score(),
                texts.count(row.category(), row.count()), row.weight(), row.points()));
        requestLayout();
    }

    public void growIn(int index) {
        Anim.growIn(fill, index);
    }
}

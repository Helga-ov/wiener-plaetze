package at.ac.hcw.ui;

import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public final class CategoryBar extends GridPane {

    static final double LABEL_WIDTH = 170;

    private final Region fill = new Region();
    private final Text valueScore = new Text();
    private final Text valueMiddle = new Text();
    private final Text valuePoints = new Text();
    private final TextFlow value = new TextFlow(valueScore, valueMiddle, valuePoints);
    private final ColumnConstraints valueColumn = new ColumnConstraints(200, 330, 330);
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
        getColumnConstraints().addAll(label, track, valueColumn);
        value.getStyleClass().add("bar-value");
        valueScore.getStyleClass().addAll("bar-value-text", "strong");
        valueMiddle.getStyleClass().add("bar-value-text");
        valuePoints.getStyleClass().addAll("bar-value-text", "strong");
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
        add(value, 2, 0);
        GridPane.setValignment(value, VPos.CENTER);
        update(row);
    }

    public void update(Row row) {
        share = row.score() / 100.0;
        fill.getStyleClass().remove("not-counted");
        if (row.weight() == 0) {
            fill.getStyleClass().add("not-counted");
        }
        if (row.weight() == 0) {
            valueScore.setText("");
            valueMiddle.setText(row.label());
            valuePoints.setText("");
        } else {
            valueScore.setText(row.score() + " %");
            valueMiddle.setText(texts.get("bar.middle", texts.count(row.category(), row.count()), row.weight()));
            valuePoints.setText(texts.get("bar.points", row.points()));
        }
        setAccessibleText(texts.get("a11y.bar", texts.category(row.category()), row.score(),
                texts.count(row.category(), row.count()), row.weight(), row.points()));
        requestLayout();
    }

    public void setCompact(boolean compact) {
        getColumnConstraints().remove(valueColumn);
        if (compact) {
            GridPane.setConstraints(value, 1, 1);
        } else {
            getColumnConstraints().add(valueColumn);
            GridPane.setConstraints(value, 2, 0, 1, 1, HPos.LEFT, VPos.CENTER);
        }
    }

    Node valueNode() {
        return value;
    }

    public void growIn(int index) {
        Anim.growIn(fill, index);
    }
}

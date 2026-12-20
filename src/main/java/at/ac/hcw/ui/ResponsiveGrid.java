package at.ac.hcw.ui;

import java.util.List;

import javafx.beans.value.ObservableBooleanValue;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;

public final class ResponsiveGrid extends GridPane {

    private final List<? extends Node> items;
    private final int wideColumns;
    private final int narrowColumns;

    public ResponsiveGrid(List<? extends Node> items, int wideColumns, int narrowColumns,
            ObservableBooleanValue wide, double gap) {
        this.items = List.copyOf(items);
        this.wideColumns = wideColumns;
        this.narrowColumns = narrowColumns;
        setHgap(gap);
        setVgap(gap);
        wide.addListener((o, old, now) -> arrange(now));
        arrange(wide.get());
    }

    private void arrange(boolean wide) {
        int columns = wide ? wideColumns : narrowColumns;
        getChildren().clear();
        getColumnConstraints().clear();
        for (int c = 0; c < columns; c++) {
            ColumnConstraints constraint = new ColumnConstraints();
            constraint.setPercentWidth(100.0 / columns);
            constraint.setFillWidth(true);
            getColumnConstraints().add(constraint);
        }
        for (int i = 0; i < items.size(); i++) {
            Node item = items.get(i);
            GridPane.setFillHeight(item, true);
            add(item, i % columns, i / columns);
        }
    }
}

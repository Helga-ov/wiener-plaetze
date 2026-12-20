package at.ac.hcw.ui;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import at.ac.hcw.Category;
import at.ac.hcw.ResultPresentation.Row;
import at.ac.hcw.Texts;
import javafx.animation.PauseTransition;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class RankedBars extends VBox {

    static final double RESORT_PAUSE_MILLIS = 150;

    private final Map<Category, CategoryBar> bars = new EnumMap<>(Category.class);
    private final PauseTransition resort = new PauseTransition(Duration.millis(RESORT_PAUSE_MILLIS));
    private final Texts texts;
    private List<Row> pending = List.of();

    public RankedBars(List<Row> rows, Texts texts) {
        super(12);
        this.texts = texts;
        getStyleClass().add("ranked-bars");
        resort.setOnFinished(e -> order(pending));
        int index = 0;
        for (Row row : rows) {
            CategoryBar bar = new CategoryBar(row, texts);
            bars.put(row.category(), bar);
            bar.growIn(index++);
        }
        order(rows);
    }

    public void setCompact(boolean compact) {
        bars.values().forEach(bar -> bar.setCompact(compact));
    }

    public void update(List<Row> rows) {
        rows.forEach(row -> bars.get(row.category()).update(row));
        pending = rows;
        if (Motion.reduced()) {
            order(rows);
        } else {
            resort.playFromStart();
        }
    }

    private void order(List<Row> rows) {
        getChildren().setAll(rows.stream().map(row -> bars.get(row.category())).toList());
    }
}

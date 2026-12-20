package at.ac.hcw.ui;

import java.util.List;

import at.ac.hcw.Category;
import at.ac.hcw.Texts;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class ZeroGroup extends VBox {

    public ZeroGroup(List<Category> zeros, Texts texts, Runnable explain) {
        super(0);
        getStyleClass().add("zero-group");
        setVisible(!zeros.isEmpty());
        setManaged(!zeros.isEmpty());
        if (zeros.isEmpty()) {
            return;
        }
        Label title = Ui.text(texts.get("zero.title").toUpperCase(texts.locale()), "type-overline", "zero-title");
        getChildren().add(title);
        for (Category c : zeros) {
            String text = texts.get("zero.row", texts.category(c))
                    + (c == Category.SPIELEN ? texts.get("zero.spielenNote") : "");
            Label label = Ui.text(text, "type-caption");
            label.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(label, Priority.ALWAYS);
            Node glyph = Glyphs.of(c);
            HBox row = Ui.row(10, glyph, label, Ui.link(texts.get("zero.why"), explain));
            row.getStyleClass().add("zero-row");
            getChildren().add(row);
        }
    }
}

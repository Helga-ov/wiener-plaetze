package at.ac.hcw.ui;

import java.util.List;

import at.ac.hcw.Texts;
import javafx.scene.layout.VBox;

public final class WhySidecar extends VBox {

    private final VBox sentences = new VBox(8);

    public WhySidecar(List<String> why, boolean empty, Texts texts) {
        super(10);
        getStyleClass().add("sidecar");
        getChildren().addAll(
                Ui.text(texts.get(empty ? "result.whyZero" : "result.why"), "title"),
                sentences,
                Ui.text(texts.get("result.radiusNote"), "type-caption"));
        update(why);
    }

    public void update(List<String> why) {
        sentences.getChildren().setAll(why.stream().map(s -> Ui.text(s, "type-body")).toList());
    }
}

package at.ac.hcw.ui;

import java.util.List;

import at.ac.hcw.Texts;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;

public final class WhySidecar extends TitledPane {

    private final VBox sentences = new VBox(8);

    public WhySidecar(List<String> why, boolean empty, Texts texts) {
        getStyleClass().add("sidecar");
        setText(texts.get(empty ? "result.whyZero" : "result.why"));
        setExpanded(empty);
        VBox content = new VBox(10, sentences, Ui.text(texts.get("result.radiusNote"), "type-caption"));
        setContent(content);
        update(why);
    }

    public void update(List<String> why) {
        sentences.getChildren().setAll(why.stream().map(s -> Ui.text(s, "type-body")).toList());
    }
}

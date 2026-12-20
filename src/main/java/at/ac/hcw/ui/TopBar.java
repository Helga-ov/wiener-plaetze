package at.ac.hcw.ui;

import javafx.scene.Node;
import javafx.scene.layout.HBox;

public final class TopBar extends HBox {

    private final HBox actions = new HBox(12);

    public TopBar(String wordmark) {
        getStyleClass().add("top-bar");
        actions.getStyleClass().add("top-actions");
        actions.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        getChildren().addAll(Ui.text(wordmark, "wordmark"), Ui.spacer(), actions);
    }

    public TopBar withAction(Node action) {
        actions.getChildren().add(action);
        return this;
    }
}

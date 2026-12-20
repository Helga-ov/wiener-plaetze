package at.ac.hcw.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public final class TopBar extends HBox {

    private final HBox actions = new HBox(12);
    private final String wordmark;
    private Node wordmarkNode;

    public TopBar(String wordmark) {
        this.wordmark = wordmark;
        getStyleClass().add("top-bar");
        actions.getStyleClass().add("top-actions");
        actions.setAlignment(Pos.CENTER_RIGHT);
        wordmarkNode = Ui.text(wordmark, "wordmark");
        getChildren().addAll(wordmarkNode, Ui.spacer(), actions);
    }

    public TopBar withHome(Runnable onHome) {
        Button link = new Button(wordmark);
        link.getStyleClass().setAll("wordmark", "wordmark-link");
        link.setOnAction(e -> onHome.run());
        link.setFocusTraversable(true);
        getChildren().set(0, link);
        wordmarkNode = link;
        return this;
    }

    public TopBar withHomeText(String accessibleText) {
        wordmarkNode.setAccessibleText(accessibleText);
        return this;
    }

    public TopBar withStep(String text) {
        actions.getChildren().add(0, Ui.text(text, "type-caption", "step-indicator"));
        return this;
    }

    public TopBar withAction(Node action) {
        actions.getChildren().add(action);
        return this;
    }

    Node wordmarkNode() {
        return wordmarkNode;
    }
}

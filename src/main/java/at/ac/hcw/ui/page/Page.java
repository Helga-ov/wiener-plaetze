package at.ac.hcw.ui.page;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

final class Page {

    static final double COLUMN_WIDTH = 816;

    private Page() {
    }

    static ScrollPane scroll(Node... sections) {
        VBox content = new VBox(sections);
        content.getStyleClass().add("page");
        content.setAlignment(Pos.TOP_CENTER);
        Region push = new Region();
        VBox.setVgrow(push, Priority.ALWAYS);
        content.getChildren().add(content.getChildren().size() - 1, push);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.viewportBoundsProperty().addListener((o, old, bounds) -> content.setMinHeight(bounds.getHeight()));
        return scroll;
    }

    static VBox column(Node... children) {
        VBox column = new VBox(16, children);
        column.getStyleClass().add("column");
        column.setMaxWidth(COLUMN_WIDTH);
        return column;
    }

    static VBox section(Node... children) {
        VBox section = new VBox(16, children);
        section.setPadding(new javafx.geometry.Insets(24, 0, 24, 0));
        section.setAlignment(Pos.TOP_CENTER);
        return section;
    }

    static void scrollTo(ScrollPane scroll, Node node) {
        Node content = scroll.getContent();
        Bounds bounds = content.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
        double range = content.getBoundsInLocal().getHeight() - scroll.getViewportBounds().getHeight();
        if (range > 0) {
            scroll.setVvalue(Math.min(1, Math.max(0, bounds.getMinY() / range)));
        }
    }
}

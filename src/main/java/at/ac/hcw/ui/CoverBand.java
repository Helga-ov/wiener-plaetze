package at.ac.hcw.ui;

import javafx.scene.Node;
import javafx.scene.layout.VBox;

public final class CoverBand extends VBox {

    public CoverBand(String extraStyleClass, Node... children) {
        super(12, children);
        getStyleClass().addAll("cover", extraStyleClass);
    }
}

package at.ac.hcw.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public final class Ornaments {

    static final double MOSER_CELL = 8;
    static final double QUAD_SIZE = 12;

    private Ornaments() {
    }

    public static Node moserBand() {
        Pane band = new Pane();
        band.getStyleClass().add("moser-band");
        band.setMinHeight(MOSER_CELL);
        band.setPrefHeight(MOSER_CELL);
        band.setMaxHeight(MOSER_CELL);
        band.widthProperty().addListener((o, old, width) -> {
            int cells = (int) Math.ceil(width.doubleValue() / MOSER_CELL);
            if (cells == band.getChildren().size()) {
                return;
            }
            band.getChildren().clear();
            for (int i = 0; i < cells; i++) {
                Rectangle cell = new Rectangle(i * MOSER_CELL, 0, MOSER_CELL, MOSER_CELL);
                cell.getStyleClass().add(i % 2 == 0 ? "moser-a" : "moser-b");
                band.getChildren().add(cell);
            }
        });
        Region rule = new Region();
        rule.getStyleClass().add("moser-rule");
        return new VBox(rule, band);
    }

    public static Node quadratl() {
        HBox squares = new HBox(4);
        squares.setAlignment(Pos.CENTER);
        squares.getStyleClass().add("quadratl");
        for (int i = 0; i < 3; i++) {
            Rectangle square = new Rectangle(QUAD_SIZE, QUAD_SIZE);
            square.getStyleClass().add("ornament");
            squares.getChildren().add(square);
        }
        return squares;
    }

    public static Node doubleRule(Node content) {
        VBox frame = new VBox(content);
        frame.getStyleClass().add("double-rule");
        return frame;
    }
}

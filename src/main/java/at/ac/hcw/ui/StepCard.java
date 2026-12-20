package at.ac.hcw.ui;

import javafx.scene.layout.VBox;

public final class StepCard extends VBox {

    public StepCard(int number, String title, String text) {
        super(8);
        getStyleClass().add("card");
        getChildren().addAll(
                Ui.text(String.valueOf(number), "step-number"),
                Ui.text(title, "step-title"),
                Ui.text(text, "step-text", "muted"));
    }
}

package at.ac.hcw.ui;

import at.ac.hcw.Controller;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class SourceFooter extends VBox {

    public SourceFooter(Controller controller) {
        super(6);
        getStyleClass().add("footer");
        CheckBox reduceMotion = new CheckBox(controller.texts().get("footer.reduceMotion"));
        reduceMotion.getStyleClass().add("type-caption");
        reduceMotion.selectedProperty().bindBidirectional(Motion.appToggleProperty());
        HBox parts = new HBox(16, Ui.text(controller.footerSource(), "type-caption"), Ui.spacer(),
                Ui.text(controller.footerDisclaimer(), "type-caption"));
        getChildren().addAll(parts, reduceMotion);
    }
}

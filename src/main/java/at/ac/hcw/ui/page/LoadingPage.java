package at.ac.hcw.ui.page;

import at.ac.hcw.Texts;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public final class LoadingPage {

    private LoadingPage() {
    }

    public static Parent create(Navigator navigator) {
        Texts texts = navigator.texts();
        ProgressBar progress = new ProgressBar(ProgressBar.INDETERMINATE_PROGRESS);
        progress.getStyleClass().add("loading-bar");
        VBox box = new VBox(16, Ui.text(texts.get("app.wordmark"), "wordmark"), progress,
                Ui.text(texts.get("loading.text"), "type-caption"));
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("page");
        return box;
    }
}

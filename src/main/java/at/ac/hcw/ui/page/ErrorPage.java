package at.ac.hcw.ui.page;

import at.ac.hcw.Texts;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.TopBar;
import at.ac.hcw.ui.Ui;
import javafx.scene.Parent;

public final class ErrorPage {

    private ErrorPage() {
    }

    public static Parent create(Navigator navigator, String message) {
        Texts texts = navigator.texts();
        return Page.scroll(new TopBar(texts.get("app.wordmark")),
                Page.section(Page.column(
                        Ui.text(texts.get("error.title"), "type-h1"),
                        Ui.text(message, "type-body"),
                        Ui.row(0, Ui.primary(texts.get("error.close"), navigator::close)))));
    }
}

package at.ac.hcw.ui.page;

import at.ac.hcw.Texts;
import at.ac.hcw.ui.CoverBand;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.Ornaments;
import at.ac.hcw.ui.SourceFooter;
import at.ac.hcw.ui.StepCard;
import at.ac.hcw.ui.TopBar;
import at.ac.hcw.ui.Ui;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;

public final class WelcomePage {

    private WelcomePage() {
    }

    public static Parent create(Navigator navigator) {
        Texts texts = navigator.texts();
        Label manual = Ui.text(texts.get("welcome.manual"), "type-body", "card");
        manual.setVisible(false);
        manual.managedProperty().bind(manual.visibleProperty());

        GridPane steps = new GridPane();
        steps.setHgap(24);
        for (int i = 1; i <= 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 3);
            steps.getColumnConstraints().add(column);
            StepCard card = new StepCard(i,
                    texts.get("welcome.step" + i + ".title"), texts.get("welcome.step" + i + ".text"));
            card.setMaxHeight(Double.MAX_VALUE);
            steps.add(card, i - 1, 0);
        }

        Button start = Ui.primary(texts.get("welcome.start"), navigator::showWeights);
        start.setDefaultButton(true);

        return Page.scroll(
                new TopBar(texts.get("app.wordmark"))
                        .withAction(Ui.link(texts.get("welcome.handbook"), () -> manual.setVisible(!manual.isVisible()))),
                new CoverBand("cover-start",
                        Ui.text(texts.get("app.wordmark"), "type-overline"),
                        Ui.text(texts.get("welcome.title"), "type-cover"),
                        Ui.text(texts.get("welcome.lead"), "type-lead", "lead")),
                Ornaments.moserBand(),
                Page.section(Page.column(steps, Ui.row(16, start), manual)),
                new SourceFooter(navigator.controller()));
    }
}

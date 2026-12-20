package at.ac.hcw.ui.page;

import at.ac.hcw.Controller;
import at.ac.hcw.ResultPresentation;
import at.ac.hcw.ScoreResult;
import at.ac.hcw.Texts;
import at.ac.hcw.ui.CoverBand;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.Ornaments;
import at.ac.hcw.ui.RankedBars;
import at.ac.hcw.ui.ScoreHero;
import at.ac.hcw.ui.SourceFooter;
import at.ac.hcw.ui.TopBar;
import at.ac.hcw.ui.Ui;
import at.ac.hcw.ui.WeightPanel;
import at.ac.hcw.ui.WhySidecar;
import at.ac.hcw.ui.ZeroGroup;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public final class ResultPage {

    private final Navigator navigator;
    private final Controller controller;
    private final Texts texts;
    private ScrollPane scroll;

    private ResultPage(Navigator navigator) {
        this.navigator = navigator;
        this.controller = navigator.controller();
        this.texts = navigator.texts();
    }

    public static Parent create(Navigator navigator) {
        return new ResultPage(navigator).build();
    }

    private Parent build() {
        ScoreResult result = controller.calculate();
        ResultPresentation presentation = controller.present(result);

        ScoreHero hero = new ScoreHero(result.total(), presentation.ratingText(), texts);
        Label stopName = Ui.text(Ui.breakable(result.stop().name()), "type-cover");
        CoverBand cover = new CoverBand(result.isEmpty() ? "score-zero" : "cover-result",
                Ui.text(texts.get("result.overline").toUpperCase(texts.locale()), "type-overline"),
                stopName, hero);

        RankedBars bars = new RankedBars(presentation.rows(), texts);
        WhySidecar sidecar = new WhySidecar(presentation.why(), result.isEmpty(), texts);
        Label weighting = Ui.text(controller.weightsChip().toUpperCase(texts.locale()), "type-overline");

        WeightPanel panel = new WeightPanel(controller, () -> {
            ScoreResult now = controller.calculate();
            ResultPresentation shown = controller.present(now);
            hero.update(now.total(), shown.ratingText());
            bars.update(shown.rows());
            sidecar.update(shown.why());
            weighting.setText(controller.weightsChip().toUpperCase(texts.locale()));
        });

        Button reset = Ui.link(texts.get("result.reset"), () -> {
            controller.reset();
            panel.sync(true);
        });
        Button other = Ui.primary(texts.get("result.otherStop"), navigator::showSearch);

        VBox sidecarBox = new VBox(sidecar);
        sidecarBox.getStyleClass().add("sidecar-box");
        ZeroGroup zeros = new ZeroGroup(presentation.zeros(), texts, () -> {
            sidecar.setExpanded(true);
            Page.scrollTo(scroll, sidecarBox);
        });

        scroll = Page.scroll(
                new TopBar(texts.get("app.wordmark")),
                cover,
                Ornaments.moserBand(),
                Page.section(Ornaments.quadratl(), Page.column(
                        weighting,
                        Ui.text(texts.get("result.title"), "type-h1"),
                        bars,
                        zeros)),
                sidecarBox,
                Page.section(Page.column(
                        Ui.text(texts.get("result.adjust"), "type-h2"),
                        panel,
                        Ornaments.doubleRule(new SourceFooter(controller)),
                        Ui.row(16, reset, Ui.spacer(), other))));
        return scroll;
    }
}

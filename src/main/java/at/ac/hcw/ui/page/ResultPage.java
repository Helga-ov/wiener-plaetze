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
import at.ac.hcw.ui.Ui;
import at.ac.hcw.ui.WeightPanel;
import at.ac.hcw.ui.WhySidecar;
import at.ac.hcw.ui.ZeroGroup;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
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

        ScoreHero hero = new ScoreHero(result.total(), presentation.ratingWord(), presentation.ratingText(), texts);
        Label stopName = Ui.text(Ui.breakable(result.stop().name()), "type-cover");
        CoverBand cover = new CoverBand(result.isEmpty() ? "score-zero" : "cover-result",
                Ui.text(texts.get("result.overline").toUpperCase(texts.locale()), "type-overline"),
                stopName, hero);

        RankedBars bars = new RankedBars(presentation.rows(), texts);
        bars.setCompact(navigator.compactProperty().get());
        navigator.compactProperty().addListener((o, old, compact) -> bars.setCompact(compact));
        WhySidecar sidecar = new WhySidecar(presentation.why(), result.isEmpty(), texts);
        Label weighting = Ui.text(controller.resultOverline().toUpperCase(texts.locale()), "type-overline");
        Label title = Ui.text(texts.get("result.title"), "type-h1");
        weighting.setMaxWidth(Double.MAX_VALUE);
        title.setMaxWidth(Double.MAX_VALUE);
        VBox heading = new VBox(8, Ornaments.quadratl(), weighting, title);
        heading.getStyleClass().add("result-heading");
        heading.setAlignment(Pos.TOP_CENTER);

        WeightPanel panel = new WeightPanel(controller, () -> {
            ScoreResult now = controller.calculate();
            ResultPresentation shown = controller.present(now);
            hero.update(now.total(), shown.ratingWord(), shown.ratingText());
            bars.update(shown.rows());
            sidecar.update(shown.why());
            weighting.setText(controller.resultOverline().toUpperCase(texts.locale()));
        });

        Button reset = Ui.link(texts.get("result.reset"), () -> {
            controller.reset();
            panel.sync(true);
        });
        Button other = Ui.primary(texts.get("result.otherStop"), navigator::showSearch);

        VBox sidecarBox = new VBox(sidecar);
        sidecarBox.getStyleClass().add("sidecar-box");
        ZeroGroup zeros = new ZeroGroup(presentation.zeros(), texts, () -> Page.scrollTo(scroll, sidecarBox));

        TitledPane disclosure = new TitledPane(texts.get("result.adjust"), panel);
        disclosure.getStyleClass().add("slider-disclosure");
        disclosure.setExpanded(false);

        HBox actions = result.isEmpty() ? Ui.row(16, Ui.spacer(), other) : Ui.row(16, reset, Ui.spacer(), other);

        scroll = Page.scroll(
                cover,
                Ornaments.moserBand(),
                Page.section(Page.column(
                        heading,
                        bars,
                        zeros)),
                sidecarBox,
                Page.section(Page.column(
                        disclosure,
                        Ornaments.doubleRule(new SourceFooter(controller)),
                        actions)));
        return scroll;
    }
}

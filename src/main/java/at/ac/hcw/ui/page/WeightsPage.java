package at.ac.hcw.ui.page;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import at.ac.hcw.Controller;
import at.ac.hcw.Template;
import at.ac.hcw.Texts;
import at.ac.hcw.ui.Glyphs;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.ResponsiveGrid;
import at.ac.hcw.ui.SourceFooter;
import at.ac.hcw.ui.StackedSplitBar;
import at.ac.hcw.ui.TemplateTile;
import at.ac.hcw.ui.TopBar;
import at.ac.hcw.ui.Ui;
import at.ac.hcw.ui.WeightPanel;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class WeightsPage {

    private final Navigator navigator;
    private final Controller controller;
    private final Texts texts;
    private final Map<Template, TemplateTile> tiles = new EnumMap<>(Template.class);
    private final TitledPane collapsed = new TitledPane();
    private final StackedSplitBar split;
    private final WeightPanel panel;

    private WeightsPage(Navigator navigator) {
        this.navigator = navigator;
        this.controller = navigator.controller();
        this.texts = navigator.texts();
        this.split = new StackedSplitBar(texts, controller.weights());
        this.panel = new WeightPanel(controller, this::afterChange);
    }

    public static Parent create(Navigator navigator) {
        return new WeightsPage(navigator).build();
    }

    private Parent build() {
        for (Template template : Template.values()) {
            tiles.put(template, new TemplateTile(template, texts, () -> choose(template)));
        }
        TemplateTile.linkArrowKeys(List.copyOf(tiles.values()));
        ResponsiveGrid tilePane = new ResponsiveGrid(List.copyOf(tiles.values()), 4, 2,
                navigator.wideProperty(), 12);

        Label sum = Ui.text(texts.get("weights.sum"), "chip", "chip-ok");
        sum.setGraphic(Glyphs.check());
        VBox sliders = new VBox(14, panel, split,
                Ui.row(8, Ui.text(texts.get("weights.autoBalance"), "type-caption"), Ui.spacer(), sum));
        StackPane holder = new StackPane();
        collapsed.getStyleClass().add("slider-disclosure");
        navigator.wideProperty().addListener((o, old, wide) -> place(holder, sliders, wide));
        place(holder, sliders, navigator.wideProperty().get());

        Button next = Ui.primary(texts.get("weights.next"), navigator::showSearch);
        next.setDefaultButton(true);
        Button reset = Ui.link(texts.get("weights.reset"), () -> {
            controller.reset();
            panel.sync(true);
        });

        afterChange();
        return Page.withFooter(new SourceFooter(controller),
                new TopBar(texts.get("app.wordmark")).withHome(navigator::showWelcome).withHomeText(texts.get("topbar.home"))
                        .withStep(texts.get("topbar.step", 1)),
                Page.section(Page.column(
                        Ui.text(texts.get("weights.overline").toUpperCase(texts.locale()), "type-overline"),
                        Ui.text(texts.get("weights.title"), "type-h1"),
                        Ui.text(texts.get("weights.hint"), "type-body", "muted"),
                        tilePane,
                        holder,
                        Ui.row(16, reset, Ui.spacer(), next))));
    }

    private void place(StackPane holder, VBox sliders, boolean wide) {
        if (wide) {
            collapsed.setContent(null);
            holder.getChildren().setAll(sliders);
        } else {
            collapsed.setContent(sliders);
            holder.getChildren().setAll(collapsed);
        }
    }

    private void choose(Template template) {
        controller.chooseTemplate(template);
        panel.sync(true);
    }

    private void afterChange() {
        split.update(controller.weights());
        Template active = controller.activeTemplate();
        tiles.forEach((template, tile) -> tile.setSelected(template == active));
        collapsed.setText(texts.get("weights.adjustTitle", controller.weightsChip()));
    }
}

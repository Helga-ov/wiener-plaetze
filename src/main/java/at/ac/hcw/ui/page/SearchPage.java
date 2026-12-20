package at.ac.hcw.ui.page;

import java.util.List;
import java.util.Locale;

import at.ac.hcw.Controller;
import at.ac.hcw.Stop;
import at.ac.hcw.StopSearch;
import at.ac.hcw.Texts;
import at.ac.hcw.ui.Glyphs;
import at.ac.hcw.ui.Navigator;
import at.ac.hcw.ui.SourceFooter;
import at.ac.hcw.ui.TopBar;
import at.ac.hcw.ui.Ui;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public final class SearchPage {

    static final int VISIBLE_ROWS = 8;
    static final double ROW_HEIGHT = 38;

    private final Navigator navigator;
    private final Controller controller;
    private final Texts texts;
    private final TextField input = new TextField();
    private final ListView<Stop> hits = new ListView<>();
    private final VBox notFound = new VBox(10);
    private final FlowPane suggestions = new FlowPane(8, 8);
    private final Button calculate;
    private final Label helper;

    private SearchPage(Navigator navigator) {
        this.navigator = navigator;
        this.controller = navigator.controller();
        this.texts = navigator.texts();
        this.calculate = Ui.primary(texts.get("search.calculate"), navigator::showResult);
        this.helper = Ui.text(texts.get("search.chooseFirst"), "type-caption");
    }

    public static Parent create(Navigator navigator) {
        return new SearchPage(navigator).build();
    }

    private Parent build() {
        input.setPromptText(texts.get("search.prompt"));
        input.getStyleClass().add("search-field");
        input.setAccessibleText(texts.get("search.title"));
        HBox.setHgrow(input, Priority.ALWAYS);
        HBox field = Ui.row(10, Glyphs.search(), input);

        hits.setCellFactory(list -> new HighlightCell());
        hits.setFixedCellSize(ROW_HEIGHT);
        hits.prefHeightProperty().bind(javafx.beans.binding.Bindings.size(hits.getItems())
                .multiply(ROW_HEIGHT).add(2));
        hits.setMaxHeight(ROW_HEIGHT * VISIBLE_ROWS + 2);
        hits.visibleProperty().bind(javafx.beans.binding.Bindings.isNotEmpty(hits.getItems()));
        hits.managedProperty().bind(hits.visibleProperty());
        hits.getSelectionModel().selectedItemProperty().addListener((o, old, stop) -> select(stop));
        hits.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER && controller.canCalculate()) {
                navigator.showResult();
            }
        });

        Label message = Ui.text(texts.get("search.notFound"), "type-body", "error-text");
        message.setGraphic(Glyphs.cross());
        message.setGraphicTextGap(8);
        notFound.getChildren().addAll(message, suggestions);
        notFound.setVisible(false);
        notFound.managedProperty().bind(notFound.visibleProperty());

        input.textProperty().addListener((o, old, text) -> search(text));
        calculate.setDefaultButton(true);
        select(null);

        Label chip = Ui.text(controller.weightsChip(), "chip");
        javafx.application.Platform.runLater(input::requestFocus);
        return Page.withFooter(new SourceFooter(controller),
                new TopBar(texts.get("app.wordmark")).withHome(navigator::showWelcome).withHomeText(texts.get("topbar.home"))
                        .withStep(texts.get("topbar.step", 2)),
                Page.section(Page.column(
                        Ui.text(texts.get("search.overline").toUpperCase(texts.locale()), "type-overline"),
                        Ui.text(texts.get("search.title"), "type-h1"),
                        Ui.row(8, chip, Ui.link(texts.get("search.change"), navigator::showWeights)),
                        field, hits, notFound,
                        Ui.row(12, calculate, helper))));
    }

    private void search(String text) {
        select(null);
        List<Stop> found = controller.search(text);
        hits.getItems().setAll(found);
        suggestions.getChildren().clear();
        boolean missing = found.isEmpty() && text.trim().length() >= StopSearch.MIN_CHARS;
        input.getStyleClass().remove("error");
        if (missing) {
            input.getStyleClass().add("error");
            for (Stop stop : controller.similar(text)) {
                suggestions.getChildren().add(Ui.secondary(texts.get("search.didYouMean", stop.name()),
                        () -> useSuggestion(stop)));
            }
        }
        notFound.setVisible(missing);
    }

    private void useSuggestion(Stop stop) {
        input.setText(stop.name());
        hits.getItems().stream().filter(s -> s.name().equals(stop.name())).findFirst()
                .ifPresent(s -> hits.getSelectionModel().select(s));
    }

    private void select(Stop stop) {
        controller.select(stop);
        calculate.setDisable(stop == null);
        helper.setVisible(stop == null);
    }

    private final class HighlightCell extends ListCell<Stop> {

        @Override
        protected void updateItem(Stop stop, boolean empty) {
            super.updateItem(stop, empty);
            setText(null);
            if (empty || stop == null) {
                setGraphic(null);
                return;
            }
            String name = stop.name();
            String query = input.getText().trim();
            int at = query.isEmpty() ? -1 : name.toLowerCase(Locale.ROOT).indexOf(query.toLowerCase(Locale.ROOT));
            TextFlow flow = new TextFlow();
            if (at < 0) {
                flow.getChildren().add(new Text(name));
            } else {
                Text match = new Text(name.substring(at, at + query.length()));
                match.getStyleClass().add("match");
                flow.getChildren().addAll(new Text(name.substring(0, at)), match,
                        new Text(name.substring(at + query.length())));
            }
            setGraphic(flow);
        }
    }
}

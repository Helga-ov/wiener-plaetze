package at.ac.hcw;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class View {

    private final Controller controller;
    private final Stage stage;
    private final BorderPane root = new BorderPane();

    public View(Controller controller, Stage stage) {
        this.controller = controller;
        this.stage = stage;
        stage.setTitle("Wiener Plätze – Adress-Score Wien");
        stage.setMinWidth(640);
        stage.setMinHeight(520);
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    private void show(Node content) {
        root.setCenter(content);
        Label footer = new Label(controller.sourceInfo());
        footer.setWrapText(true);
        footer.setPadding(new Insets(8));
        footer.setStyle("-fx-font-size: 11; -fx-text-fill: #555;");
        root.setBottom(footer);
    }

    private static VBox page(Node... children) {
        VBox box = new VBox(12, children);
        box.setPadding(new Insets(24));
        return box;
    }

    private static Label title(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 22; -fx-font-weight: bold;");
        l.setWrapText(true);
        return l;
    }

    public void showFatalError(String message) {
        Label text = new Label(message);
        text.setWrapText(true);
        Button close = new Button("Beenden");
        close.setOnAction(e -> stage.close());
        root.setCenter(page(title("Fehler beim Start"), text, close));
    }

    public void showWelcome() {
        Label steps = new Label("""
                1. Gewichtung einstellen oder Vorlage wählen
                2. Haltestelle wählen
                3. Score ansehen""");
        Label manual = new Label("So funktioniert es: Mit den Reglern legst du fest, wie wichtig dir Grün, "
                + "Kultur & Lernen, Öffi und Spielen sind (Summe immer 100 %). Danach suchst du eine Wiener "
                + "Haltestelle. Die Anwendung zählt die Einrichtungen im Umkreis von 500 m und berechnet einen "
                + "Score von 0 bis 100.");
        manual.setWrapText(true);
        manual.setVisible(false);
        manual.managedProperty().bind(manual.visibleProperty());
        Button go = new Button("Los geht’s");
        go.setDefaultButton(true);
        go.setOnAction(e -> showWeights());
        Button help = new Button("Handbuch");
        help.setOnAction(e -> manual.setVisible(!manual.isVisible()));
        show(page(title("Wie gut passt die Umgebung zu dir?"), steps, new HBox(8, go, help), manual));
    }

    public void showWeights() {
        Label status = new Label();
        WeightSliders sliders = new WeightSliders(status, null);

        HBox templates = new HBox(8);
        for (Template t : Template.values()) {
            Button b = new Button(t.label());
            b.setTooltip(new javafx.scene.control.Tooltip(t.description()));
            b.setOnAction(e -> {
                controller.chooseTemplate(t);
                sliders.refresh();
            });
            templates.getChildren().add(b);
        }
        Button reset = new Button("Zurücksetzen");
        reset.setOnAction(e -> {
            controller.reset();
            sliders.refresh();
        });
        Button next = new Button("Weiter");
        next.setDefaultButton(true);
        next.setOnAction(e -> showSearch());
        sliders.onChange(() -> reset.setDisable(controller.isDefaultWeights()));
        sliders.refresh();

        show(page(title("Gewichtung einstellen"), sliders.grid(),
                new Label("Keine Lust? Vorlage wählen (belegt die Regler nur vor):"), templates,
                status, new HBox(8, reset, next)));
    }

    public void showSearch() {
        TextField input = new TextField();
        input.setPromptText("Haltestelle eingeben, z. B. Karlsplatz");
        ListView<Stop> hits = new ListView<>();
        hits.setPrefHeight(240);
        Label hint = new Label();
        hint.setWrapText(true);
        HBox suggestions = new HBox(8);
        Button calc = new Button("Score berechnen");
        calc.setDisable(true);
        calc.setDefaultButton(true);

        input.textProperty().addListener((obs, old, text) -> {
            controller.select(null);
            calc.setDisable(true);
            List<Stop> found = controller.search(text);
            hits.getItems().setAll(found);
            suggestions.getChildren().clear();
            hint.setText("");
            if (found.isEmpty() && text.trim().length() >= StopSearch.MIN_CHARS) {
                hint.setText("Keine Haltestelle gefunden für „" + text.trim()
                        + "“. Prüfe die Schreibweise oder wähle einen ähnlichen Namen.");
                for (Stop s : controller.similar(text)) {
                    Button b = new Button(s.name());
                    b.setOnAction(e -> input.setText(s.name()));
                    suggestions.getChildren().add(b);
                }
            }
        });
        hits.getSelectionModel().selectedItemProperty().addListener((obs, old, stop) -> {
            if (stop != null) {
                controller.select(stop);
                calc.setDisable(false);
            }
        });
        calc.setOnAction(e -> showResult());

        Button change = new Button("Ändern");
        change.setOnAction(e -> showWeights());
        HBox current = new HBox(8, new Label("Gewichtung: " + controller.weightsLabel()), change);
        current.setAlignment(Pos.CENTER_LEFT);

        show(page(title("Haltestelle wählen"), current, input, hits, hint, suggestions, calc));
        input.requestFocus();
    }

    public void showResult() {
        Label total = new Label();
        total.setStyle("-fx-font-size: 40; -fx-font-weight: bold;");
        Label empty = new Label();
        empty.setWrapText(true);
        Map<Category, ProgressBar> bars = new EnumMap<>(Category.class);
        Map<Category, Label> values = new EnumMap<>(Category.class);
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        int row = 0;
        for (Category c : Category.values()) {
            ProgressBar bar = new ProgressBar(0);
            bar.setPrefWidth(260);
            Label value = new Label();
            bars.put(c, bar);
            values.put(c, value);
            grid.addRow(row++, new Label(c.label()), bar, value);
        }

        Runnable update = () -> {
            ScoreResult r = controller.calculate();
            total.setText(r.total() + " / 100");
            for (Category c : Category.values()) {
                bars.get(c).setProgress(r.score(c) / 100.0);
                values.get(c).setText(r.score(c) + " Punkte (" + r.count(c) + " gefunden)");
            }
            empty.setText(r.isEmpty() ? "Warum 0 Punkte? Im Umkreis von " + r.radiusMeters()
                    + " m wurden in den Daten keine Einrichtungen gefunden. Das ist kein Fehler der Anwendung."
                    : "");
        };

        Label status = new Label();
        WeightSliders sliders = new WeightSliders(status, update);
        sliders.refresh();
        Button reset = new Button("Zurücksetzen");
        reset.setOnAction(e -> {
            controller.reset();
            sliders.refresh();
        });
        Button other = new Button("Andere Haltestelle wählen");
        other.setOnAction(e -> showSearch());

        update.run();
        VBox content = page(title(controller.selectedStop().name()), total, empty, grid,
                new Label("Gewichtung anpassen:"), sliders.grid(), status, new HBox(8, reset, other));
        VBox.setVgrow(grid, Priority.NEVER);
        show(content);
    }

    private final class WeightSliders {

        private final Map<Category, Slider> sliders = new EnumMap<>(Category.class);
        private final Map<Category, Label> labels = new EnumMap<>(Category.class);
        private final GridPane grid = new GridPane();
        private final Label status;
        private Runnable afterChange;
        private boolean updating;

        WeightSliders(Label status, Runnable afterChange) {
            this.status = status;
            this.afterChange = afterChange;
            grid.setHgap(12);
            grid.setVgap(8);
            int row = 0;
            for (Category c : Category.values()) {
                Slider s = new Slider(0, 100, 25);
                s.setPrefWidth(300);
                Label l = new Label();
                sliders.put(c, s);
                labels.put(c, l);
                s.valueProperty().addListener((obs, old, v) -> {
                    if (!updating) {
                        controller.changeWeight(c, (int) Math.round(v.doubleValue()));
                        refresh();
                    }
                });
                grid.addRow(row++, new Label(c.label()), s, l);
            }
        }

        void onChange(Runnable extra) {
            Runnable before = afterChange;
            afterChange = before == null ? extra : () -> {
                before.run();
                extra.run();
            };
        }

        void refresh() {
            updating = true;
            Weights w = controller.weights();
            for (Category c : Category.values()) {
                sliders.get(c).setValue(w.get(c));
                labels.get(c).setText(w.get(c) + " %");
            }
            updating = false;
            status.setText(controller.weightsLabel() + " · Summe 100 %");
            if (afterChange != null) {
                afterChange.run();
            }
        }

        GridPane grid() {
            return grid;
        }
    }
}

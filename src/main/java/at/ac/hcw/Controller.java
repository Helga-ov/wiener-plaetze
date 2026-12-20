package at.ac.hcw;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javafx.stage.Stage;

public class Controller {

    static final Path DATA_DIR = Path.of("data");

    private static final Logger LOG = Logger.getLogger(Controller.class.getName());

    private final Model model;
    private View view;
    private Weights weights = Weights.equal();
    private Template template;
    private boolean templateAdjusted;
    private Stop selected;

    public Controller(Model model) {
        this.model = model;
    }

    public void start(Stage stage) {
        view = new View(this, stage);
        try {
            model.load(DATA_DIR);
            view.showWelcome();
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.SEVERE, "Daten konnten nicht geladen werden", e);
            view.showFatalError("Die Daten konnten nicht geladen werden. Prüfe, ob der Ordner \""
                    + DATA_DIR.toAbsolutePath() + "\" alle Dateien enthält (siehe README).");
        }
    }

    public Weights weights() {
        return weights;
    }

    public String weightsLabel() {
        if (template == null) {
            return "Eigene Gewichtung";
        }
        return templateAdjusted ? template.label() + " (angepasst)" : template.label();
    }

    public Template activeTemplate() {
        if (template != null) {
            return templateAdjusted ? null : template;
        }
        return isDefaultWeights() ? Template.AUSGEWOGEN : null;
    }

    public boolean isDefaultWeights() {
        return weights.equals(Weights.equal());
    }

    public void chooseTemplate(Template chosen) {
        template = chosen;
        templateAdjusted = false;
        weights = chosen.weights();
    }

    public void changeWeight(Category category, int value) {
        Weights changed = weights.with(category, value);
        if (!changed.equals(weights) && template != null) {
            templateAdjusted = true;
        }
        weights = changed;
    }

    public void reset() {
        template = null;
        templateAdjusted = false;
        weights = Weights.equal();
    }

    public List<Stop> search(String query) {
        return model.search().search(query);
    }

    public List<Stop> similar(String query) {
        return model.search().similar(query);
    }

    public void select(Stop stop) {
        selected = stop;
    }

    public Stop selectedStop() {
        return selected;
    }

    public boolean canCalculate() {
        return selected != null;
    }

    public ScoreResult calculate() {
        if (selected == null) {
            throw new IllegalStateException("Keine Haltestelle gewählt");
        }
        return model.calculator().calculate(selected, weights);
    }

    public String sourceInfo() {
        return "Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · Lizenz CC BY 4.0 · Datenstand: "
                + model.dataVersion();
    }
}

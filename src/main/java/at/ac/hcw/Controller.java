package at.ac.hcw;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

import at.ac.hcw.ui.Navigator;
import javafx.concurrent.Task;
import javafx.stage.Stage;

public class Controller {

    static final Path DATA_DIR = Path.of("data");

    private static final Logger LOG = Logger.getLogger(Controller.class.getName());

    private final Model model;
    private Weights weights = Weights.equal();
    private Template template;
    private boolean templateAdjusted;
    private Stop selected;
    private final Locale locale = Locale.GERMAN;

    public Controller(Model model) {
        this.model = model;
    }

    public void start(Stage stage) {
        Navigator navigator = new Navigator(this, stage);
        navigator.showLoading();
        Task<Void> load = new Task<>() {
            @Override
            protected Void call() throws IOException {
                model.load(DATA_DIR);
                return null;
            }
        };
        load.setOnSucceeded(e -> navigator.showWelcome());
        load.setOnFailed(e -> {
            LOG.log(Level.SEVERE, "Daten konnten nicht geladen werden", load.getException());
            navigator.showFatalError(texts().get("error.data", DATA_DIR.toAbsolutePath()));
        });
        Thread thread = new Thread(load, "daten-laden");
        thread.setDaemon(true);
        thread.start();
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

    public Texts texts() {
        return Texts.of(locale);
    }

    public String weightsChip() {
        return texts().get("weights.chip", weightingName(), weightValues());
    }

    public String resultOverline() {
        Texts t = texts();
        String name = activeTemplate() != null || template != null
                ? t.get("result.overlineTemplate", weightingName())
                : weightingName();
        return t.get("weights.chip", name, weightValues());
    }

    private String weightingName() {
        Texts t = texts();
        Template active = activeTemplate();
        if (active != null) {
            return t.template(active);
        }
        if (template != null) {
            return t.get("weights.adjusted", t.template(template));
        }
        return t.get("weights.own");
    }

    private String weightValues() {
        return Arrays.stream(Category.values())
                .map(c -> String.valueOf(weights.get(c)))
                .collect(Collectors.joining(" / "));
    }

    public ResultPresentation present(ScoreResult result) {
        return ResultPresentation.of(result, weights, activeTemplate(), texts());
    }

    public String footerSource() {
        return texts().get("footer.source", germanDate(model.dataVersion()));
    }

    public String footerDisclaimer() {
        return texts().get("footer.disclaimer");
    }

    private static String germanDate(String iso) {
        try {
            return LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    public String sourceInfo() {
        return "Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · Lizenz CC BY 4.0 · Datenstand: "
                + model.dataVersion();
    }
}

package at.ac.hcw;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import at.ac.hcw.ui.Motion;
import at.ac.hcw.ui.Theme;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    private static final Logger LOG = Logger.getLogger(App.class.getName());

    public static void main(String[] args) {
        setUpLogFile();
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Theme.loadFonts(Theme.FONTS);
        Motion.init();
        new Controller(new Model()).start(stage);
    }

    private static void setUpLogFile() {
        try {
            Files.createDirectories(Path.of("logs"));
            FileHandler file = new FileHandler("logs/wiener-plaetze.log", true);
            file.setFormatter(new SimpleFormatter());
            Logger.getLogger("at.ac.hcw").addHandler(file);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Logdatei konnte nicht angelegt werden, Ausgabe nur in der Konsole", e);
        }
    }
}

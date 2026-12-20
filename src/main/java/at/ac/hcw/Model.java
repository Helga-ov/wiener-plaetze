package at.ac.hcw;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class Model {

    static final String STOPS_FILE = "_wienerlinien-ogd-haltestellen.csv";
    static final String VERSION_FILE = "_wienerlinien-ogd-version.csv";
    static final Map<String, Category> PLACE_FILES = placeFiles();

    private static final Logger LOG = Logger.getLogger(Model.class.getName());

    private List<Stop> stops = List.of();
    private String dataVersion = "unbekannt";
    private ScoreCalculator calculator;
    private StopSearch search;

    private static Map<String, Category> placeFiles() {
        Map<String, Category> files = new LinkedHashMap<>();
        files.put("_PARKINFOOGD.json", Category.GRUEN);
        files.put("_SPIELPLATZPUNKTOGD.json", Category.SPIELEN);
        files.put("_MUSEUMOGD.json", Category.KULTUR);
        files.put("_BUECHEREIOGD.json", Category.KULTUR);
        files.put("_SEHENSWUERDIGOGD.json", Category.KULTUR);
        files.put("_UNIVERSITAETOGD.json", Category.KULTUR);
        files.put("_VOLKSHOCHSCHULEOGD.json", Category.KULTUR);
        files.put("_MUSIKSINGSCHULEOGD.json", Category.KULTUR);
        return Map.copyOf(files);
    }

    public void load(Path dataDir) throws IOException {
        DataLoader loader = new DataLoader();
        List<Stop> loadedStops = loader.loadStops(find(dataDir, STOPS_FILE));
        List<Place> places = new ArrayList<>();
        for (Map.Entry<String, Category> e : PLACE_FILES.entrySet()) {
            places.addAll(loader.loadPlaces(find(dataDir, e.getKey()), e.getValue()));
        }
        dataVersion = loader.loadDataVersion(find(dataDir, VERSION_FILE));
        stops = loadedStops;
        calculator = new ScoreCalculator(places, stops);
        search = new StopSearch(stops);
        LOG.info("Daten bereit: " + stops.size() + " Haltestellen, " + places.size() + " Einrichtungen, Stand "
                + dataVersion);
    }

    static Path find(Path dir, String suffix) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(p -> p.getFileName().toString().endsWith(suffix))
                    .max(Comparator.naturalOrder())
                    .orElseThrow(() -> new NoSuchFileException(dir + File.separator + "*" + suffix));
        }
    }

    public List<Stop> stops() {
        return stops;
    }

    public String dataVersion() {
        return dataVersion;
    }

    public ScoreCalculator calculator() {
        return calculator;
    }

    public StopSearch search() {
        return search;
    }
}

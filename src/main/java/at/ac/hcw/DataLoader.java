package at.ac.hcw;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

public class DataLoader {

    private static final Logger LOG = Logger.getLogger(DataLoader.class.getName());

    public List<Stop> loadStops(Path csv) throws IOException {
        long start = System.currentTimeMillis();
        List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Leere Datei: " + csv);
        }
        List<String> header = Arrays.asList(lines.get(0).strip().split(";"));
        int id = header.indexOf("DIVA");
        int name = header.indexOf("PlatformText");
        int municipality = header.indexOf("Municipality");
        int lon = header.indexOf("Longitude");
        int lat = header.indexOf("Latitude");
        if (id < 0 || name < 0 || municipality < 0 || lon < 0 || lat < 0) {
            throw new IOException("Unerwartete Spalten in " + csv + ": " + header);
        }
        int needed = Math.max(Math.max(Math.max(id, name), Math.max(municipality, lon)), lat) + 1;

        List<Stop> stops = new ArrayList<>();
        int skipped = 0;
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] f = line.strip().split(";", -1);
            Stop stop = f.length < needed ? null
                    : toStop(f[id], f[name], f[municipality], f[lat], f[lon]);
            if (stop == null) {
                skipped++;
            } else {
                stops.add(stop);
            }
        }
        LOG.info("Haltestellen geladen: " + csv.getFileName() + ", " + stops.size() + " gültig, "
                + skipped + " übersprungen, " + (System.currentTimeMillis() - start) + " ms");
        if (skipped > 0) {
            LOG.warning(skipped + " Haltestellen ungültig oder außerhalb Wiens");
        }
        return stops;
    }

    private static Stop toStop(String id, String name, String municipality, String lat, String lon) {
        if (id.isBlank() || name.isBlank() || !"Wien".equals(municipality.strip())) {
            return null;
        }
        try {
            double la = Double.parseDouble(lat.strip());
            double lo = Double.parseDouble(lon.strip());
            return la == 0 || lo == 0 ? null : new Stop(id.strip(), name.strip(), la, lo);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public List<Place> loadPlaces(Path geoJson, Category category) throws IOException {
        long start = System.currentTimeMillis();
        JsonArray features;
        try (Reader reader = Files.newBufferedReader(geoJson, StandardCharsets.UTF_8)) {
            features = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("features");
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            throw new IOException("Ungültiges GeoJSON: " + geoJson, e);
        }
        if (features == null) {
            throw new IOException("Kein 'features'-Array in " + geoJson);
        }

        List<Place> places = new ArrayList<>();
        int skipped = 0;
        for (JsonElement element : features) {
            Place place = toPlace(element, category);
            if (place == null) {
                skipped++;
            } else {
                places.add(place);
            }
        }
        LOG.info("Datensatz geladen: " + geoJson.getFileName() + ", " + places.size() + " gültig, "
                + skipped + " übersprungen, " + (System.currentTimeMillis() - start) + " ms");
        return places;
    }

    private static Place toPlace(JsonElement element, Category category) {
        if (!element.isJsonObject()) {
            return null;
        }
        JsonObject feature = element.getAsJsonObject();
        JsonElement geometry = feature.get("geometry");
        if (geometry == null || !geometry.isJsonObject()) {
            return null;
        }
        JsonObject g = geometry.getAsJsonObject();
        if (!g.has("type") || !"Point".equals(g.get("type").getAsString())) {
            return null;
        }
        JsonArray coords = g.getAsJsonArray("coordinates");
        if (coords == null || coords.size() < 2) {
            return null;
        }
        double lon = coords.get(0).getAsDouble();
        double lat = coords.get(1).getAsDouble();
        if (lat == 0 || lon == 0) {
            return null;
        }
        return new Place(nameOf(feature), category, lat, lon);
    }

    private static String nameOf(JsonObject feature) {
        JsonElement props = feature.get("properties");
        if (props != null && props.isJsonObject()) {
            for (String key : List.of("NAME", "ANL_NAME")) {
                JsonElement v = props.getAsJsonObject().get(key);
                if (v != null && !v.isJsonNull() && !v.getAsString().isBlank()) {
                    return v.getAsString().strip();
                }
            }
        }
        return "Ohne Namen";
    }

    public String loadDataVersion(Path versionCsv) throws IOException {
        List<String> lines = Files.readAllLines(versionCsv, StandardCharsets.UTF_8);
        if (lines.size() < 2 || lines.get(1).length() < 10) {
            throw new IOException("Kein Datenstand in " + versionCsv);
        }
        return lines.get(1).substring(0, 10);
    }
}

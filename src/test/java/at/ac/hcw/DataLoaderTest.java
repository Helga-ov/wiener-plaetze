package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataLoaderTest {

    @TempDir
    Path dir;

    private final DataLoader loader = new DataLoader();

    private Path write(String name, String content) throws IOException {
        return Files.writeString(dir.resolve(name), content, StandardCharsets.UTF_8);
    }

    @Test
    void readsStopsAndSkipsInvalidAndOutsideVienna() throws IOException {
        Path csv = write("haltestellen.csv", """
                DIVA;PlatformText;Municipality;MunicipalityID;Longitude;Latitude\r
                60200657;Karlsplatz;Wien;49000001;16.3699;48.2005\r
                60200001;Ohne Koordinate;Wien;49000001;0;0\r
                60200002;;Wien;49000001;16.39;48.17\r
                60200003;Kaputt;Wien;49000001;abc;48.17\r
                60200004;Mödling Bahnhof;Mödling;31716;16.29;48.08\r
                60200005;Zu kurz\r
                """);
        List<Stop> stops = loader.loadStops(csv);
        assertEquals(1, stops.size());
        Stop s = stops.get(0);
        assertEquals("60200657", s.id());
        assertEquals("Karlsplatz", s.name());
        assertEquals(48.2005, s.lat(), 1e-9);
        assertEquals(16.3699, s.lon(), 1e-9);
    }

    @Test
    void readsGeoJsonPointsWithNameOrAnlName() throws IOException {
        Path json = write("parks.json", """
                {"type":"FeatureCollection","features":[
                 {"type":"Feature","geometry":{"type":"Point","coordinates":[16.35,48.19]},
                  "properties":{"ANL_NAME":"Ernst-Arnold-Park"}},
                 {"type":"Feature","geometry":{"type":"Point","coordinates":[16.29,48.17]},
                  "properties":{"NAME":"Bücherei Hietzing"}},
                 {"type":"Feature","geometry":null,"properties":{"NAME":"Ohne Geometrie"}},
                 {"type":"Feature","geometry":{"type":"Point","coordinates":[0,0]},"properties":{"NAME":"Null"}},
                 {"type":"Feature","geometry":{"type":"Polygon","coordinates":[]},"properties":{"NAME":"Fläche"}}
                ]}
                """);
        List<Place> places = loader.loadPlaces(json, Category.GRUEN);
        assertEquals(2, places.size());
        assertEquals("Ernst-Arnold-Park", places.get(0).name());
        assertEquals(48.19, places.get(0).lat(), 1e-9);
        assertEquals(16.35, places.get(0).lon(), 1e-9);
        assertEquals(Category.GRUEN, places.get(1).category());
    }

    @Test
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> loader.loadStops(dir.resolve("fehlt.csv")));
        assertThrows(IOException.class, () -> loader.loadPlaces(dir.resolve("fehlt.json"), Category.KULTUR));
    }

    @Test
    void csvWithoutRequiredColumnsThrowsIOException() throws IOException {
        Path csv = write("falsch.csv", "A;B;C\n1;2;3\n");
        assertThrows(IOException.class, () -> loader.loadStops(csv));
    }

    @Test
    void brokenJsonThrowsIOException() throws IOException {
        Path json = write("kaputt.json", "{ das ist kein json");
        assertThrows(IOException.class, () -> loader.loadPlaces(json, Category.KULTUR));
    }

    @Test
    void readsDataVersionDate() throws IOException {
        Path csv = write("version.csv",
                "DateValidFrom;VersionDate\r\n2026-12-07T10:50:01+01:00;2026-12-07T10:50:01+01:00\r\n");
        assertEquals("2026-12-07", loader.loadDataVersion(csv));
    }
}

package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ControllerTest {

    @TempDir
    Path dir;

    private Controller controller;

    private static final String EMPTY_GEOJSON = "{\"type\":\"FeatureCollection\",\"features\":[]}";

    private void write(String name, String content) throws IOException {
        Files.writeString(dir.resolve(name), content, StandardCharsets.UTF_8);
    }

    private void writeAllDataFiles() throws IOException {
        write("2026-12-07_wienerlinien-ogd-haltestellen.csv", """
                DIVA;PlatformText;Municipality;MunicipalityID;Longitude;Latitude
                1;Karlsplatz;Wien;49000001;16.3699;48.2005
                2;Stephansplatz;Wien;49000001;16.3731;48.2085
                3;Am Stadtrand;Wien;49000001;16.20;48.30
                """);
        write("2026-12-07_wienerlinien-ogd-version.csv", "DateValidFrom;VersionDate\n2026-12-07T10:50:01+01:00;x\n");
        write("2026-12-07_PARKINFOOGD.json", """
                {"features":[{"geometry":{"type":"Point","coordinates":[16.3700,48.2010]},
                "properties":{"ANL_NAME":"Resselpark"}}]}
                """);
        for (String suffix : Model.PLACE_FILES.keySet()) {
            if (!Files.exists(dir.resolve("2026-12-07" + suffix))) {
                write("2026-12-07" + suffix, EMPTY_GEOJSON);
            }
        }
    }

    @BeforeEach
    void setUp() throws IOException {
        writeAllDataFiles();
        Model model = new Model();
        model.load(dir);
        controller = new Controller(model);
    }

    @Test
    void startsWithEqualWeightsAndOwnWeighting() {
        assertEquals(Weights.equal(), controller.weights());
        assertEquals("Eigene Gewichtung", controller.weightsLabel());
    }

    @Test
    void templateSetsSlidersAndAdjustingMarksIt() {
        controller.chooseTemplate(Template.STUDENT);
        assertEquals(Template.STUDENT.weights(), controller.weights());
        assertEquals("Student:in", controller.weightsLabel());
        controller.changeWeight(Category.GRUEN, 50);
        assertEquals(50, controller.weights().get(Category.GRUEN));
        assertEquals("Student:in (angepasst)", controller.weightsLabel());
    }

    @Test
    void resetRestoresDefaultAndKeepsSelectedStop() {
        Stop karlsplatz = controller.search("Karls").get(0);
        controller.select(karlsplatz);
        controller.chooseTemplate(Template.FAMILIE);
        assertFalse(controller.isDefaultWeights());
        controller.reset();
        assertTrue(controller.isDefaultWeights());
        assertEquals("Eigene Gewichtung", controller.weightsLabel());
        assertEquals(karlsplatz, controller.selectedStop());
    }

    @Test
    void calculateWithoutSelectionIsNotPossible() {
        assertNull(controller.selectedStop());
        assertFalse(controller.canCalculate());
        assertThrows(IllegalStateException.class, () -> controller.calculate());
    }

    @Test
    void weightsStayWhenStopChanges() {
        controller.changeWeight(Category.KULTUR, 70);
        Weights before = controller.weights();
        controller.select(controller.search("Karls").get(0));
        controller.select(controller.search("Steph").get(0));
        assertEquals(before, controller.weights());
    }

    @Test
    void endToEndKarlsplatzFindsParkAndNeighbourStop() {
        controller.select(controller.search("Karls").get(0));
        ScoreResult r = controller.calculate();
        assertEquals(1, r.count(Category.GRUEN));
        assertEquals(0, r.count(Category.OEFFI));
        assertTrue(r.total() > 0);
    }

    @Test
    void stopWithoutAnythingNearbyGivesEmptyResult() {
        controller.select(controller.search("Stadtrand").get(0));
        ScoreResult r = controller.calculate();
        assertEquals(0, r.total());
        assertTrue(r.isEmpty());
    }

    @Test
    void sourceInfoContainsSourceLicenseAndDate() {
        String info = controller.sourceInfo();
        assertTrue(info.contains("data.wien.gv.at"));
        assertTrue(info.contains("CC BY 4.0"));
        assertTrue(info.contains("2026-12-07"));
    }

    @Test
    void missingDataFileGivesClearException() throws IOException {
        Files.delete(dir.resolve("2026-12-07_PARKINFOOGD.json"));
        NoSuchFileException e = assertThrows(NoSuchFileException.class, () -> new Model().load(dir));
        assertTrue(e.getMessage().contains("PARKINFOOGD"));
    }

    @Test
    void defaultWeightsActivateAusgewogen() {
        assertEquals(Template.AUSGEWOGEN, controller.activeTemplate());
        assertEquals("Eigene Gewichtung", controller.weightsLabel());
    }

    @Test
    void manualChangeClearsActiveTile() {
        controller.chooseTemplate(Template.STUDENT);
        assertEquals(Template.STUDENT, controller.activeTemplate());
        controller.changeWeight(Category.GRUEN, 50);
        assertNull(controller.activeTemplate());
    }

    @Test
    void chipShowsActiveTemplateAndWeights() {
        assertEquals("Ausgewogen · 25 / 25 / 25 / 25", controller.weightsChip());
        controller.chooseTemplate(Template.STUDENT);
        assertEquals("Student:in · 20 / 40 / 30 / 10", controller.weightsChip());
        controller.changeWeight(Category.GRUEN, 50);
        assertTrue(controller.weightsChip().startsWith("Student:in (angepasst) · "));
    }

    @Test
    void chipForOwnWeighting() {
        controller.changeWeight(Category.GRUEN, 40);
        assertTrue(controller.weightsChip().startsWith("Eigene Gewichtung · 40 / "));
    }

    @Test
    void resultOverlineNamesTemplate() {
        controller.chooseTemplate(Template.STUDENT);
        assertEquals("Vorlage Student:in · 20 / 40 / 30 / 10", controller.resultOverline());
    }

    @Test
    void resultOverlineForOwnWeighting() {
        controller.changeWeight(Category.GRUEN, 40);
        assertTrue(controller.resultOverline().startsWith("Eigene Gewichtung · 40 / "));
    }

    @Test
    void footerIsSplitIntoSourceAndDisclaimer() {
        assertEquals("Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · CC BY 4.0 · Stand 07.12.2026",
                controller.footerSource());
        assertEquals("Kein offizielles Angebot der Stadt Wien", controller.footerDisclaimer());
    }
}

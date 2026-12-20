package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GeoTest {

    @Test
    void samePointHasDistanceZero() {
        assertEquals(0.0, Geo.distanceMeters(48.2, 16.37, 48.2, 16.37), 1e-9);
    }

    @Test
    void karlsplatzToStephansplatzIsAbout900Meters() {
        double d = Geo.distanceMeters(48.2005, 16.3699, 48.2085, 16.3731);
        assertEquals(920, d, 30);
    }

    @Test
    void distanceIsSymmetric() {
        double ab = Geo.distanceMeters(48.17, 16.38, 48.28, 16.44);
        double ba = Geo.distanceMeters(48.28, 16.44, 48.17, 16.38);
        assertEquals(ab, ba, 1e-9);
    }

    @Test
    void oneHundredthDegreeLatitudeIsAbout1112Meters() {
        assertEquals(1112, Geo.distanceMeters(48.0, 16.0, 48.01, 16.0), 2);
    }
}

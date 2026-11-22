package rights.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import rights.io.AirportTable;
import rights.io.DataPaths;
import rights.model.Airport;

/**
 * A cross-check of the haversine arithmetic against a second formula written here, the spherical law of
 * cosines. It is not a comparison with sourced distances: no reference distance is typed in.
 */
class GreatCircleTest {

    private final AirportTable airports = AirportTable.load(Path.of(DataPaths.AIRPORTS));
    private final GreatCircle greatCircle = new GreatCircle();

    @Test
    void crossCheckAgainstTheSphericalLawOfCosinesForFivePairs() {
        String[][] pairs = {{"DUB", "MAD"}, {"CDG", "AMS"}, {"HEL", "TFS"}, {"FRA", "JFK"}, {"AMS", "SIN"}};
        for (String[] pair : pairs) {
            Airport a = airports.get(pair[0]);
            Airport b = airports.get(pair[1]);
            double second = lawOfCosines(a, b);
            assertEquals(second, greatCircle.km(a, b), second * 0.001, pair[0] + " to " + pair[1]);
        }
    }

    @Test
    void theDistanceIsZeroFromAnAirportToItselfAndTheSameBothWays() {
        Airport dub = airports.get("DUB");
        Airport sin = airports.get("SIN");
        assertEquals(0.0, greatCircle.km(dub, dub), 1e-9);
        assertEquals(greatCircle.km(dub, sin), greatCircle.km(sin, dub), 1e-9);
    }

    private static double lawOfCosines(Airport a, Airport b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double lon = Math.toRadians(b.lon() - a.lon());
        double cosine = Math.sin(lat1) * Math.sin(lat2) + Math.cos(lat1) * Math.cos(lat2) * Math.cos(lon);
        return GreatCircle.EARTH_RADIUS_KM * Math.acos(cosine);
    }
}

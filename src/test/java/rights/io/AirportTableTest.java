package rights.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.model.Airport;
import rights.model.Zone;

class AirportTableTest {

    private static final String HEADER = "code,name,country,lat,lon,zone";
    private static final String ALPHA = "AAA,Alpha Field,IE,53.5,-6.25,EU_EEA_CH";

    /** The country codes behind the zone column, as listed in airports/AIRPORTS_SOURCE.md. */
    private static final List<String> ZONE_COUNTRIES = List.of("AT", "BE", "BG", "HR", "CY", "CZ", "DK", "EE",
            "FI", "FR", "DE", "GR", "HU", "IE", "IT", "LV", "LT", "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI",
            "ES", "SE", "IS", "LI", "NO", "CH");

    @TempDir
    Path dir;

    @Test
    void anAirportIsLoadedAndFoundByItsCode() throws IOException {
        AirportTable table = AirportTable.load(write(HEADER, ALPHA, "BBB,\"Beta, North\",GB,51.5,-0.5,OTHER"));
        assertEquals(new Airport("AAA", "Alpha Field", "IE", 53.5, -6.25, Zone.EU_EEA_CH), table.get("AAA"));
        assertEquals("Beta, North", table.get("BBB").name());
        assertEquals(Zone.OTHER, table.get("BBB").zone());
        assertEquals(List.of("AAA", "BBB"), table.codes());
    }

    @Test
    void anUnknownCodeIsAnErrorThatNamesTheCode() throws IOException {
        AirportTable table = AirportTable.load(write(HEADER, ALPHA));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> table.get("ZZZ"));
        assertEquals("unknown airport code: ZZZ", e.getMessage());
    }

    @Test
    void aBadZoneValueIsRefusedWithTheLineAndTheValue() throws IOException {
        Path file = write(HEADER, ALPHA, "BBB,Beta,GB,51.5,-0.5,EUROPE");
        CsvException e = assertThrows(CsvException.class, () -> AirportTable.load(file));
        assertTrue(e.getMessage().startsWith(Csv.shown(file) + " line 3: column 'zone'"), e.getMessage());
        assertTrue(e.getMessage().endsWith("but was 'EUROPE'"), e.getMessage());
    }

    @Test
    void aBadCoordinateOrARepeatedCodeIsRefused() throws IOException {
        Path words = write(HEADER, "AAA,Alpha Field,IE,north,-6.25,EU_EEA_CH");
        assertTrue(assertThrows(CsvException.class, () -> AirportTable.load(words)).getMessage().contains("'lat'"));
        Path range = write(HEADER, "AAA,Alpha Field,IE,153.5,-6.25,EU_EEA_CH");
        assertTrue(assertThrows(CsvException.class, () -> AirportTable.load(range)).getMessage().contains("range"));
        Path twice = write(HEADER, ALPHA, "AAA,Again,IE,1,1,OTHER");
        assertTrue(assertThrows(CsvException.class, () -> AirportTable.load(twice)).getMessage().contains("twice"));
    }

    @Test
    void withGivesANewTableAndLeavesTheOriginalUnchanged() throws IOException {
        AirportTable original = AirportTable.load(write(HEADER, ALPHA));
        Airport extra = new Airport("QQQ", "Extra", "US", 40.5, -73.5, Zone.OTHER);
        AirportTable bigger = original.with(extra);
        assertEquals(extra, bigger.get("QQQ"));
        assertEquals(List.of("AAA", "QQQ"), bigger.codes());
        assertEquals(List.of("AAA"), original.codes());
        assertThrows(IllegalArgumentException.class, () -> original.get("QQQ"));
        assertThrows(IllegalArgumentException.class, () -> bigger.with(extra));
    }

    @Test
    void theShippedAirportFileLoadsAndItsZoneColumnFollowsTheCountryList() {
        AirportTable table = AirportTable.load(Path.of(DataPaths.AIRPORTS));
        assertTrue(table.codes().size() <= 40, "at most 40 airports, found " + table.codes().size());
        assertTrue(table.codes().containsAll(List.of("DUB", "MAD")));
        for (String code : table.codes()) {
            Airport airport = table.get(code);
            Zone fromCountry = ZONE_COUNTRIES.contains(airport.country()) ? Zone.EU_EEA_CH : Zone.OTHER;
            assertEquals(fromCountry, airport.zone(), "zone of " + code + " in country " + airport.country());
        }
    }

    private Path write(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "airports", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}

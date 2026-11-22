package rights.rules;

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
import rights.io.Csv;
import rights.io.CsvException;

/** Made-up thresholds only. The real names and numbers live in the rule pack, not in this test. */
class ThresholdsTest {

    private static final String HEADER = "name,value,unit,comparison,source";
    private static final String WAIT = "toy_wait_min,45,minutes,wait at or above,Toy rule 1";
    private static final String NOTICE = "toy_notice_days,3,days,notice at or above,Toy rule 2";
    private static final String RANGE = "toy_range_km,800,km,distance at or below,Toy rule 3";

    @TempDir
    Path dir;

    @Test
    void eachThresholdIsReadThroughTheMethodForItsUnit() throws IOException {
        Thresholds thresholds = load(HEADER, WAIT, NOTICE, RANGE);
        assertEquals(45, thresholds.minutes("toy_wait_min"));
        assertEquals(3, thresholds.days("toy_notice_days"));
        assertEquals(800, thresholds.km("toy_range_km"));
        assertEquals(List.of("toy_wait_min", "toy_notice_days", "toy_range_km"), thresholds.names());
        assertEquals("Toy rule 2", thresholds.source("toy_notice_days"));
        assertEquals("distance at or below", thresholds.comparison("toy_range_km"));
    }

    @Test
    void anUnknownNameIsAnErrorThatNamesIt() throws IOException {
        Thresholds thresholds = load(HEADER, WAIT);
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> thresholds.minutes("toy_missing"));
        assertEquals("unknown threshold: toy_missing", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> thresholds.source("toy_missing"));
    }

    @Test
    void askingInTheWrongUnitIsAnError() throws IOException {
        Thresholds thresholds = load(HEADER, WAIT, NOTICE, RANGE);
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> thresholds.days("toy_wait_min"));
        assertEquals("threshold toy_wait_min is in minutes and was asked for in days", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> thresholds.km("toy_notice_days"));
        assertThrows(IllegalArgumentException.class, () -> thresholds.minutes("toy_range_km"));
    }

    @Test
    void aBadUnitAMissingSourceOrARepeatedNameIsRefusedWithItsLine() {
        assertTrue(loadError(HEADER, WAIT, "toy_b,3,hours,at or above,Toy 2").contains(" line 3: threshold toy_b"));
        assertTrue(loadError(HEADER, "toy_a,45,minutes,at or above,").endsWith(" line 2: column 'source' is empty"));
        assertTrue(loadError(HEADER, WAIT, WAIT).endsWith(" line 3: threshold toy_wait_min appears twice"));
        assertTrue(loadError(HEADER, "toy_a,soon,minutes,at or above,Toy rule 1").contains("'value' must be a whole"));
    }

    private Thresholds load(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "thresholds", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return Thresholds.fromRows(Csv.rows(file));
    }

    private String loadError(String... lines) {
        return assertThrows(CsvException.class, () -> load(lines)).getMessage();
    }
}

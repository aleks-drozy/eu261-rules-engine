package rights.rules;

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

/**
 * Made-up thresholds only. The real numbers live in the rule pack, not in this test, and the only real names are
 * the two the order test needs, because the order rule names its limits. The three
 * accessor tests were given back for the planted work (DECISIONS.md P5): the boundary checks read every real
 * threshold through its accessor, so a wrong accessor fails them.
 */
class ThresholdsTest {

    private static final String HEADER = "name,value,unit,comparison,source";
    private static final String WAIT = "toy_wait_min,45,minutes,wait at or above,Toy rule 1";

    @TempDir
    Path dir;

    @Test
    void aBadUnitAMissingSourceOrARepeatedNameIsRefusedWithItsLine() {
        assertTrue(loadError(HEADER, WAIT, "toy_b,3,hours,at or above,Toy 2").contains(" line 3: threshold toy_b"));
        assertTrue(loadError(HEADER, "toy_a,45,minutes,at or above,").endsWith(" line 2: column 'source' is empty"));
        assertTrue(loadError(HEADER, WAIT, WAIT).endsWith(" line 3: threshold toy_wait_min appears twice"));
        assertTrue(loadError(HEADER, "toy_a,soon,minutes,at or above,Toy rule 1").contains("'value' must be a whole"));
    }

    /** Review finding of 2026-11-22: a care line set above the next band's loaded, and the audit passed it. */
    @Test
    void aLimitAboveTheNextStepOfItsScaleIsRefused() {
        String error = loadError(HEADER, "care_delay_short_min,50,minutes,a,Toy",
                "care_delay_medium_min,40,minutes,b,Toy");
        assertTrue(error.contains("care_delay_short_min (50) must not be above care_delay_medium_min (40)"), error);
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

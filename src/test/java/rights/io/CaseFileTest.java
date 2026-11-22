package rights.io;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The expected answers in these rows are made up to exercise the loader. They are not readings of any rule. Only
 * the guard against local-time arithmetic is kept here: the other four tests were given back for the planted
 * work (DECISIONS.md P5), which says where their claims are still tested.
 */
class CaseFileTest {

    private static final String HEADER = "id,event,origin,destination,carrier_is_eu,sched_dep,actual_dep,"
            + "sched_arr,actual_arr,notice_days,reroute_dep,reroute_arr,extraordinary,distance_km_override,"
            + "expected_in_scope,expected_compensation_eur,expected_care,expected_refund,citation,authored_by";
    private static final String DELAY = "T1,DELAY,AAA,BBB,Y,2026-03-14T09:30Z,2026-03-14T10:10Z,"
            + "2026-03-14T13:00+01:00,2026-03-14T13:35+01:00,,,,N,,Y,0,NONE,NONE,\"made up, with a comma\",test";

    @TempDir
    Path dir;

    @Test
    void aTimestampWithoutAnOffsetOrWithABadDateIsRefused() throws IOException {
        assertRefused(" line 2: column 'actual_dep'", DELAY.replace("2026-03-14T10:10Z", "2026-03-14T10:10"));
        assertRefused(" line 2: column 'sched_dep'", DELAY.replace("2026-03-14T09:30Z", "2026-02-30T09:30Z"));
    }

    private void assertRefused(String expectedText, String badRow) throws IOException {
        Path file = write(HEADER, badRow);
        CsvException e = assertThrows(CsvException.class, () -> CaseFile.load(file));
        assertTrue(e.getMessage().contains(expectedText), e.getMessage());
    }

    private Path write(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "cases", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}

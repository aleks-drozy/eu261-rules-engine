package rights.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.io.CaseFile.CaseRow;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Fired;
import rights.model.Outcome;
import rights.model.Refund;

/** The expected answers in these rows are made up to exercise the loader. They are not readings of any rule. */
class CaseFileTest {

    private static final String HEADER = "id,event,origin,destination,carrier_is_eu,sched_dep,actual_dep,"
            + "sched_arr,actual_arr,notice_days,reroute_dep,reroute_arr,extraordinary,distance_km_override,"
            + "expected_in_scope,expected_compensation_eur,expected_care,expected_refund,citation,authored_by";
    private static final String DELAY = "T1,DELAY,AAA,BBB,Y,2026-03-14T09:30Z,2026-03-14T10:10Z,"
            + "2026-03-14T13:00+01:00,2026-03-14T13:35+01:00,,,,N,,Y,0,NONE,NONE,\"made up, with a comma\",test";
    private static final String CANCELLATION = "T2,CANCELLATION,BBB,AAA,N,2026-05-02T18:00+02:00,,"
            + "2026-05-02T19:30+01:00,,3,2026-05-03T07:00+02:00,2026-05-03T08:30+01:00,Y,812.5,"
            + "N,7,MEALS_CALLS_AND_HOTEL,REFUND_OR_REROUTE,made up,test";

    @TempDir
    Path dir;

    @Test
    void aDelayRowAndACancellationRowComeBackFieldByField() throws IOException {
        List<CaseRow> rows = CaseFile.load(write(HEADER, DELAY, CANCELLATION));
        assertEquals(2, rows.size());
        CaseFacts delay = new CaseFacts("T1", EventType.DELAY, "AAA", "BBB", true, time("2026-03-14T09:30Z"),
                time("2026-03-14T10:10Z"), time("2026-03-14T13:00+01:00"), time("2026-03-14T13:35+01:00"),
                null, null, null, false, null);
        assertEquals(delay, rows.get(0).facts());
        assertEquals(new Outcome(true, 0, Care.NONE, Refund.NONE, 0, List.of()), rows.get(0).expected());
        assertEquals("made up, with a comma", rows.get(0).citation());
        assertEquals("test", rows.get(0).authoredBy());
        CaseFacts cancelled = new CaseFacts("T2", EventType.CANCELLATION, "BBB", "AAA", false,
                time("2026-05-02T18:00+02:00"), null, time("2026-05-02T19:30+01:00"), null, 3,
                time("2026-05-03T07:00+02:00"), time("2026-05-03T08:30+01:00"), true, 812.5);
        assertEquals(cancelled, rows.get(1).facts());
        Outcome expected = new Outcome(false, 7, Care.MEALS_CALLS_AND_HOTEL, Refund.REFUND_OR_REROUTE, 0, List.of());
        assertEquals(expected, rows.get(1).expected());
    }

    @Test
    void aBadEnumValueIsRefusedWithTheLineTheColumnAndTheValue() throws IOException {
        Path file = write(HEADER, DELAY, CANCELLATION.replace("CANCELLATION", "DIVERSION"));
        CsvException e = assertThrows(CsvException.class, () -> CaseFile.load(file));
        assertTrue(e.getMessage().startsWith(Csv.shown(file) + " line 3: column 'event'"), e.getMessage());
        assertTrue(e.getMessage().endsWith("but was 'DIVERSION'"), e.getMessage());
        assertRefused(" line 2: column 'expected_care'", DELAY.replace("NONE,NONE", "SNACKS,NONE"));
    }

    @Test
    void aTimestampWithoutAnOffsetOrWithABadDateIsRefused() throws IOException {
        assertRefused(" line 2: column 'actual_dep'", DELAY.replace("2026-03-14T10:10Z", "2026-03-14T10:10"));
        assertRefused(" line 2: column 'sched_dep'", DELAY.replace("2026-03-14T09:30Z", "2026-02-30T09:30Z"));
    }

    @Test
    void aRowWhoseCellsDoNotFitItsEventIsRefused() throws IOException {
        assertRefused("a DELAY row needs", DELAY.replace("2026-03-14T13:35+01:00", ""));
        assertRefused("a DELAY row needs", DELAY.replace(",,,,N,,Y", ",2,,,N,,Y"));
        assertRefused("a CANCELLATION row needs", CANCELLATION.replace(",,3,", ",,,"));
        assertRefused("a CANCELLATION row needs", CANCELLATION.replace(",,3,", ",,-1,"));
        assertRefused("both be filled or both be empty", CANCELLATION.replace("2026-05-03T07:00+02:00", ""));
        Path sameId = write(HEADER, DELAY, DELAY);
        CsvException e = assertThrows(CsvException.class, () -> CaseFile.load(sameId));
        assertTrue(e.getMessage().endsWith(" line 3: case id T1 appears twice"), e.getMessage());
    }

    @Test
    void matchingIgnoresTheDistanceAndTheTrail() throws IOException {
        CaseRow row = CaseFile.load(write(HEADER, DELAY)).get(0);
        List<Fired> trail = List.of(new Fired("a_table", "R1", "an article", "a note"));
        assertTrue(row.matches(new Outcome(true, 0, Care.NONE, Refund.NONE, 1234.5, trail)));
        assertFalse(row.matches(new Outcome(true, 1, Care.NONE, Refund.NONE, 0, List.of())));
        assertFalse(row.matches(new Outcome(false, 0, Care.NONE, Refund.NONE, 0, List.of())));
        assertFalse(row.matches(new Outcome(true, 0, Care.MEALS_AND_CALLS, Refund.NONE, 0, List.of())));
        assertFalse(row.matches(new Outcome(true, 0, Care.NONE, Refund.REFUND, 0, List.of())));
    }

    private void assertRefused(String expectedText, String badRow) throws IOException {
        Path file = write(HEADER, badRow);
        CsvException e = assertThrows(CsvException.class, () -> CaseFile.load(file));
        assertTrue(e.getMessage().contains(expectedText), e.getMessage());
    }

    private static OffsetDateTime time(String text) {
        return OffsetDateTime.parse(text);
    }

    private Path write(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "cases", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}

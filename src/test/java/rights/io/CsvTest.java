package rights.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The CSV reader with malformed rows, and the case file loader built on it. CaseFileTest was folded in here
 * (DECISIONS.md, review findings of 2026-11-22). The expected answers in the case rows are made up to exercise
 * the loader. They are not readings of any rule.
 */
class CsvTest {

    private static final String CASE_HEADER = "id,event,origin,destination,carrier_is_eu,sched_dep,actual_dep,"
            + "sched_arr,actual_arr,notice_days,reroute_dep,reroute_arr,extraordinary,distance_km_override,"
            + "expected_in_scope,expected_compensation_eur,expected_care,expected_refund,citation,authored_by";
    private static final String DELAY = "T1,DELAY,AAA,BBB,Y,2026-03-14T09:30Z,2026-03-14T10:10Z,"
            + "2026-03-14T13:00+01:00,2026-03-14T13:35+01:00,,,,N,,Y,0,NONE,NONE,\"made up, with a comma\",test";

    @TempDir
    Path dir;

    @Test
    void rowsComeBackInFileOrderKeyedByTheHeader() throws IOException {
        List<Map<String, String>> rows = Csv.read(write("name,value", "a,1", "b,", "c,3"));
        assertEquals(3, rows.size());
        assertEquals(List.of("name", "value"), List.copyOf(rows.get(0).keySet()));
        assertEquals("a", rows.get(0).get("name"));
        assertEquals("", rows.get(1).get("value"));
        assertEquals("3", rows.get(2).get("value"));
    }

    @Test
    void aQuotedFieldMayHoldAComma() throws IOException {
        List<Map<String, String>> rows = Csv.read(write("id,note", "1,\"Art 5(1)(c), then Art 7\""));
        assertEquals("Art 5(1)(c), then Art 7", rows.get(0).get("note"));
    }

    @Test
    void aQuoteInsideAQuotedFieldIsWrittenTwice() throws IOException {
        List<Map<String, String>> rows = Csv.read(write("id,note", "1,\"the \"\"final destination\"\"\"", "2,\"\""));
        assertEquals("the \"final destination\"", rows.get(0).get("note"));
        assertEquals("", rows.get(1).get("note"));
    }

    @Test
    void aRaggedRowIsRefusedWithTheFileAndTheLineNumber() throws IOException {
        Path file = write("a,b,c", "1,2,3", "1,2");
        CsvException e = assertThrows(CsvException.class, () -> Csv.read(file));
        assertEquals(Csv.shown(file) + " line 3: expected 3 fields but found 2", e.getMessage());
        assertTrue(e.getMessage().indexOf('\\') < 0, "the path is printed with forward slashes");
    }

    @Test
    void anUnreadableRowIsRefusedWithItsLineNumber() throws IOException {
        Path open = write("a,b", "1,2", "3,4", "5,\"never closed");
        assertTrue(assertThrows(CsvException.class, () -> Csv.read(open)).getMessage().contains(" line 4: "));
        Path trailing = write("a,b", "\"1\"x,2");
        assertTrue(assertThrows(CsvException.class, () -> Csv.read(trailing)).getMessage().contains(" line 2: "));
    }

    @Test
    void aMissingFileIsReportedByName() {
        Path missing = dir.resolve("nowhere.csv");
        CsvException e = assertThrows(CsvException.class, () -> Csv.read(missing));
        assertEquals(Csv.shown(missing) + ": file not found", e.getMessage());
    }

    @Test
    void anEmptyFileIsRefusedAndAHeaderAloneGivesNoRows() throws IOException {
        Path empty = write();
        CsvException e = assertThrows(CsvException.class, () -> Csv.read(empty));
        assertTrue(e.getMessage().contains("empty"), e.getMessage());
        assertEquals(List.of(), Csv.read(write("a,b")));
    }

    @Test
    void aRepeatedColumnNameOrAByteOrderMarkIsRefused() throws IOException {
        Path repeated = write("a,b,a", "1,2,3");
        assertTrue(assertThrows(CsvException.class, () -> Csv.read(repeated)).getMessage().contains(" line 1: "));
        Path marked = write((char) 0xFEFF + "a,b", "1,2");
        assertTrue(assertThrows(CsvException.class, () -> Csv.read(marked)).getMessage().contains("byte order"));
    }

    @Test
    void aCellIsReportedWithItsColumnWhenItCannotBeRead() throws IOException {
        CsvRow row = Csv.rows(write("n,flag", "x,Y", "7,maybe")).get(1);
        assertEquals(7, row.wholeNumber("n"));
        assertTrue(assertThrows(CsvException.class, () -> row.yesNo("flag")).getMessage().contains(" line 3: "));
        assertTrue(assertThrows(CsvException.class, () -> row.text("gone")).getMessage().contains("'gone'"));
    }

    /** The guard against local-time arithmetic: a case time must carry its offset. */
    @Test
    void aCaseTimestampWithoutAnOffsetOrWithABadDateIsRefused() throws IOException {
        assertCaseRefused(" line 2: column 'actual_dep'", DELAY.replace("2026-03-14T10:10Z", "2026-03-14T10:10"));
        assertCaseRefused(" line 2: column 'sched_dep'", DELAY.replace("2026-03-14T09:30Z", "2026-02-30T09:30Z"));
    }

    /**
     * Review findings of 2026-11-22: each of these case rows was loaded and given a confident answer. CsvRow
     * refuses the seconds and the NaN, the same check that now refuses a NaN airport coordinate.
     */
    @Test
    void aCaseWithSecondsOrAValueThatBreaksTheFormatIsRefused() throws IOException {
        assertCaseRefused("'actual_arr' must be a time in whole minutes", DELAY.replace("13:35+01", "13:35:30+01"));
        assertCaseRefused("'distance_km_override' must be a finite number", DELAY.replace(",N,,Y,", ",N,NaN,Y,"));
        assertCaseRefused("distance_km_override must be above 0", DELAY.replace(",N,,Y,", ",N,-1,Y,"));
        assertCaseRefused("origin and destination must differ", DELAY.replace("AAA,BBB", "AAA,AAA"));
        assertCaseRefused("each arrival must be later", DELAY.replace("2026-03-14T13:35+01:00", "2026-03-14T10:05Z"));
    }

    private void assertCaseRefused(String expectedText, String badRow) throws IOException {
        Path file = write(CASE_HEADER, badRow);
        CsvException e = assertThrows(CsvException.class, () -> CaseFile.load(file));
        assertTrue(e.getMessage().contains(expectedText), e.getMessage());
    }

    private Path write(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "data", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}

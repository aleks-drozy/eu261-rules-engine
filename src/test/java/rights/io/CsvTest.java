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

class CsvTest {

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

    private Path write(String... lines) throws IOException {
        Path file = Files.createTempFile(dir, "data", ".csv");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }
}

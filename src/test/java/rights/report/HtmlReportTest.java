package rights.report;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.io.DataPaths;

/** The report page: one UTF-8 file with the charset tag, the status statement, the tables and no script. */
class HtmlReportTest {

    @TempDir
    Path temp;

    @Test
    void thePageHasTheCharsetTheStatusStatementTheTablesAndNoScript() throws IOException {
        Path page = temp.resolve("report").resolve("index.html");
        HtmlReport.write(page);
        String html = Files.readString(page, StandardCharsets.UTF_8);
        String status = Files.readAllLines(Path.of(DataPaths.RULE_PACK_NOTES), StandardCharsets.UTF_8).get(0);
        assertTrue(status.startsWith("Implements Regulation (EC) No 261/2004 as in force on "), status);
        assertTrue(html.startsWith("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n"), "head");
        assertTrue(html.contains("<p>" + status + "</p>"), "status statement");
        assertFalse(html.contains("<script"), "the page holds no script");
        assertFalse(html.contains("http"), "the page loads nothing from the network");
        for (String file : HtmlReport.PACK_FILES) {
            assertTrue(html.contains("<h2>rules/eu261-2004/" + file + "</h2>\n<table>\n<tr><th>"), file);
        }
        assertTrue(html.contains("<tr><td>C001</td><td>DUB -&gt; MAD</td>"), "a case row, with the arrow escaped");
        assertTrue(html.contains("<p>" + PlantedSection.lines(Path.of("")).get(0) + "</p>"), "planted section");
    }

    @Test
    void aPageThatCannotBeWrittenIsAnError() throws IOException {
        Path notAFolder = Files.writeString(temp.resolve("report"), "a file where the folder should be");
        UncheckedIOException e = assertThrows(UncheckedIOException.class,
                () -> HtmlReport.write(notAFolder.resolve("index.html")));
        assertTrue(e.getMessage().startsWith("cannot write the report "), e.getMessage());
    }
}

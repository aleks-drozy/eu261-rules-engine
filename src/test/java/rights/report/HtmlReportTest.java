package rights.report;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.io.DataPaths;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.rules.RulePack;

/**
 * The report page: one UTF-8 file with the charset tag, the status statement, the tables and no script. Also two
 * parts it shows: the planted-bug section on an evidence file with no totals line, and the key fact of a case.
 */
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
        for (String file : RulePack.FILES) {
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

    /** Review finding of 2026-11-22: the totals were read from a fixed line, and a short file crashed the demo. */
    @Test
    void aRoundFileWithNoTotalsLineIsShownAsUnreadable() throws IOException {
        Files.createDirectories(temp.resolve("evidence"));
        Files.writeString(temp.resolve(DataPaths.ROUND1), "Planted-bug scoreboard, round 1\n", StandardCharsets.UTF_8);
        String round1 = PlantedSection.lines(temp).get(0);
        assertTrue(round1.endsWith("(evidence/round1.txt): unreadable"), round1);
    }

    /** Review finding of 2026-11-22: an early arrival was shown as "arrival +-1h-30" in the case table. */
    @Test
    void anEarlyArrivalIsShownWithOneMinusSign() {
        OffsetDateTime at = OffsetDateTime.parse("2025-05-13T10:00Z");
        String fact = SampleOutput.keyFact(new CaseFacts("T", EventType.DELAY, "DUB", "MAD", true, at, at, at,
                at.minusMinutes(90), null, null, null, false, null));
        assertTrue(fact.equals("arrival -1h30"), fact);
    }
}

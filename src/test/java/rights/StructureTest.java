package rights;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import rights.io.Csv;
import rights.io.DataPaths;
import rights.report.LineCounter;
import rights.rules.DecisionTable;
import rights.rules.Row;
import rights.rules.RulePack;
import rights.rules.Thresholds;

/** The size limits of the build, the airport file limit, and an article and a source in the rule pack. */
class StructureTest {

    private static final int MAX_AIRPORTS = 40;

    @Test
    void javaSourcesStayInsideTheThreeSizeLimits() {
        LineCounter.Totals totals = LineCounter.count(Path.of(""));
        assertTrue(totals.codeLines() <= LineCounter.MAX_TOTAL_LINES, "Java lines: " + totals.codeLines());
        assertTrue(totals.longestLine() <= LineCounter.MAX_LINE_LENGTH, "longest line: " + totals.longestLineAt());
        assertTrue(totals.largestClass() <= LineCounter.MAX_CLASS_LINES, "largest: " + totals.largestClassFile());
    }

    @Test
    void theAirportFileHasAtMostFortyRows() {
        int rows = Csv.read(Path.of(DataPaths.AIRPORTS)).size();
        assertTrue(rows > 0 && rows <= MAX_AIRPORTS, rows + " airport rows");
    }

    /** Moved here from RealPackTest. The what-if pack was cut at the gate, so the shipped pack is the only one. */
    @Test
    void everyRowHasAnArticleAndEveryThresholdHasASource() {
        RulePack pack = RulePack.load(Path.of(DataPaths.RULE_PACK));
        for (DecisionTable table : pack.tables()) {
            for (Row row : table.rows()) {
                String where = table.name() + " row " + row.id() + ": " + row.article();
                assertTrue(row.article().contains("Art ") || row.article().contains("para "), where);
                assertFalse(row.note().isBlank(), where);
            }
        }
        Thresholds thresholds = pack.thresholds();
        assertFalse(thresholds.names().isEmpty());
        for (String name : thresholds.names()) {
            String source = thresholds.source(name);
            assertTrue(source.contains("Art ") || source.contains("para "), name + " has source: " + source);
            assertFalse(thresholds.comparison(name).isBlank(), name);
        }
    }
}

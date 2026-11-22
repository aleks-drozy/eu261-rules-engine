package rights.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import rights.checks.CheckCatalogue;
import rights.io.CaseFile;
import rights.io.DataPaths;

class CountsTest {

    @Test
    void blockHasSixAsciiLinesWithTheCountedFigures() {
        Path root = Path.of("");
        LineCounter.Totals totals = LineCounter.count(root.toAbsolutePath());
        String block = Counts.block();
        String[] lines = block.split("\n");
        assertEquals(6, lines.length, block);
        assertTrue(lines[0].startsWith("Java lines "), block);
        assertTrue(lines[0].contains(": " + totals.codeLines() + " in " + totals.files() + " files"), block);
        assertTrue(lines[1].startsWith("Longest line: " + totals.longestLine() + " characters at src/"), block);
        assertTrue(lines[2].startsWith("Largest class: " + totals.largestClass() + " lines in src/"), block);
        assertTrue(lines[3].matches("Checks in the catalogue: " + CheckCatalogue.all(root).size()
                + " \\(worked case \\d+, boundary \\d+, property \\d+, table \\d+, time \\d+\\)"), lines[3]);
        assertEquals("Worked cases: " + CaseFile.load(root.resolve(DataPaths.CASES)).size(), lines[4]);
        assertTrue(lines[5].matches("Planted bugs registered: \\d+"), lines[5]);
        for (int i = 0; i < block.length(); i++) {
            assertTrue(block.charAt(i) < 128, "non-ASCII character at index " + i);
        }
        assertFalse(block.contains("\\"), block);
        assertFalse(block.contains("\r"), block);
    }
}

package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.io.DataPaths;

/** The audit command: what it prints and its exit code, on the shipped pack and on broken copies of it. */
class MainAuditTest {

    private static final List<String> RULE_FILES =
            List.of("thresholds.csv", "scope.csv", "compensation.csv", "care.csv", "refund.csv");

    @TempDir
    Path temp;

    private String printed;

    @Test
    void theShippedPackIsCleanAndEachTableGetsOneLine() {
        assertEquals(0, run("audit"));
        List<String> lines = printed.lines().toList();
        assertEquals(6, lines.size(), printed);
        assertEquals("Table check of rule pack eu261-2004", lines.get(0));
        List<String> tables = List.of("scope", "compensation", "care", "refund");
        for (int i = 0; i < tables.size(); i++) {
            String line = lines.get(i + 1);
            assertTrue(line.matches(tables.get(i) + ": [1-9][0-9]* combinations checked, gaps 0, overlaps 0"), line);
        }
        assertTrue(lines.get(5).startsWith("PASS"), lines.get(5));
        assertEquals(0, run("audit", "--pack", DataPaths.RULE_PACK));
    }

    @Test
    void aDeletedRowIsAGapAndTheUncoveredCombinationIsPrinted() throws IOException {
        Path copy = copyOfThePackWith("refund.csv", "RF1,DELAY,N,NONE,", null);
        assertEquals(1, run("audit", "--pack", copy.toString()));
        assertTrue(printed.contains("refund: 4 combinations checked, gaps 1, overlaps 0"), printed);
        assertTrue(printed.contains("  gap: no row matches event=DELAY, dep_delay_ge_5h=N"), printed);
        assertTrue(printed.contains("scope: 8 combinations checked, gaps 0, overlaps 0"), printed);
        assertTrue(printed.strip().endsWith("FAIL: at least one gap or overlap"), printed);
    }

    @Test
    void aWidenedRowIsAnOverlapAndBothRowsAreNamed() throws IOException {
        Path copy = copyOfThePackWith("refund.csv", "RF1,DELAY,N,NONE,", "RF1,DELAY,*,NONE,");
        assertEquals(1, run("audit", "--pack", copy.toString()));
        assertTrue(printed.contains("refund: 4 combinations checked, gaps 0, overlaps 1"), printed);
        assertTrue(printed.contains("  overlap: rows RF1 and RF2 both match event=DELAY, dep_delay_ge_5h=Y"), printed);
    }

    @Test
    void aBadFlagIsBadUsageAndAMissingPackIsAFailedAudit() {
        assertEquals(2, run("audit", "--folder", DataPaths.RULE_PACK));
        assertEquals(Main.USAGE, printed.strip());
        assertEquals(2, run("audit", "--pack"));
        assertEquals(2, run("audit", "--pack", DataPaths.RULE_PACK, "extra"));
        assertEquals(1, run("audit", "--pack", temp.resolve("no-such-pack").toString()));
        assertTrue(printed.startsWith("audit: the rule pack cannot be loaded: "), printed);
        assertTrue(printed.contains("no-such-pack/thresholds.csv: file not found"), printed);
    }

    private int run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        printed = bytes.toString(StandardCharsets.UTF_8);
        return code;
    }

    /** Copies the shipped pack to a temp folder. In one file, the line starting with the given text is
     *  replaced by a line with the new start, or dropped when the new start is null. */
    private Path copyOfThePackWith(String file, String lineStart, String newStart) throws IOException {
        Path copy = Files.createDirectory(temp.resolve("broken-pack"));
        for (String name : RULE_FILES) {
            Path source = Path.of(DataPaths.RULE_PACK, name);
            StringBuilder text = new StringBuilder();
            for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
                boolean hit = name.equals(file) && line.startsWith(lineStart);
                if (hit && newStart != null) {
                    text.append(newStart).append(line.substring(lineStart.length())).append('\n');
                } else if (!hit) {
                    text.append(line).append('\n');
                }
            }
            Files.writeString(copy.resolve(name), text.toString(), StandardCharsets.UTF_8);
        }
        return copy;
    }
}

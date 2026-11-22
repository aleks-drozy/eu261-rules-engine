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
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.CaseFile.CaseRow;
import rights.io.DataPaths;
import rights.model.Outcome;
import rights.report.CasesCommand;
import rights.rules.RulePack;

/**
 * The command line: exit 2 with the usage line for bad usage, the cases and check commands, the audit command on
 * the shipped pack and on broken copies of it, and the scoreboard's refusal to overwrite a file. MainAuditTest and
 * MainCasesTest were folded in here, and the exit code of demo, sample, counts and scoreboard is asserted in
 * AsciiOutputTest (DECISIONS.md, review findings of 2026-11-22).
 */
class MainUsageTest {

    @TempDir
    Path temp;

    private String printed;

    @Test
    void noCommandAnUnknownCommandOrABadFlagIsBadUsage() {
        List<String[]> bad = List.of(new String[] {}, new String[] {"nonsense"}, new String[] {"demo", "--opne"},
                new String[] {"demo", "--open", "extra"}, new String[] {"sample", "--all"},
                new String[] {"report", "index.html"}, new String[] {"counts", "--write"}, new String[] {"cases", "x"},
                new String[] {"check", "--case"}, new String[] {"check", "--id", "C001"},
                new String[] {"check", "--case", "C001", "--verbose"}, new String[] {"audit", "--pack", "a\0b"},
                new String[] {"scoreboard", "--round", "1\nD99 | SURVIVED", "--frozen-at", "abc1234", "--write", "x"},
                new String[] {"scoreboard", "--round", "1", "--frozen-at", "not-a-hash", "--write", "x"},
                new String[] {"scoreboard", "--round", "1", "--frozen-at", "abc1234", "--write", "a\0b"});
        for (String[] args : bad) {
            assertEquals(2, run(args), String.join(" ", args));
            assertEquals(Main.USAGE, printed.strip(), String.join(" ", args));
        }
    }

    @Test
    void everyWorkedCaseMatchesAndTheDublinToMadridCaseExplainsItself() {
        assertEquals(0, run("cases"));
        List<String> lines = printed.lines().toList();
        assertEquals(2, lines.size(), printed);
        assertTrue(lines.get(0).matches("Worked cases: (\\d+) ran, \\1 match"), lines.get(0));
        assertTrue(Integer.parseInt(lines.get(0).split(" ")[2]) >= 60, lines.get(0));
        assertEquals("PASS: all worked cases match", lines.get(1));
        assertEquals(0, run("check", "--case", "C001", "--explain"));
        assertTrue(printed.contains("band SHORT"), printed);
        assertTrue(printed.contains("compensation row CP03: Art 7(1)(a); Sturgeon para 61"), printed);
        assertTrue(printed.contains("Compensation: EUR 250"), printed);
        assertTrue(printed.strip().endsWith("PASS"), printed);
        assertEquals(2, run("check", "--case", "C999"));
        assertEquals("check: unknown case id C999", printed.strip());
    }

    @Test
    void aCaseWithAnotherExpectedAnswerIsAMismatchAndExitsOne() {
        Engine engine = EngineFactory.standard(Path.of(""));
        CaseRow real = CaseFile.load(Path.of(DataPaths.CASES)).get(0);
        Outcome other = new Outcome(true, real.expected().compensationEur() + 1, real.expected().care(),
                real.expected().refund(), 0, List.of());
        CaseRow altered = new CaseRow(real.facts(), other, real.citation(), real.authoredBy());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        assertEquals(1, CasesCommand.runAll(engine, List.of(real, altered), out));
        assertEquals(1, CasesCommand.checkOne(engine, List.of(altered), real.facts().id(), false, out));
        String text = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(text.startsWith("MISMATCH " + real.facts().id() + ": expected in scope Y, EUR "), text);
        assertTrue(text.contains("Worked cases: 2 ran, 1 match"), text);
        assertTrue(text.contains("FAIL: the engine and the case differ"), text);
    }

    @Test
    void theScoreboardRefusesAnEvidenceFileThatExistsBeforeItRunsAnything() throws IOException {
        Path existing = Files.writeString(temp.resolve("round1.txt"), "kept\n", StandardCharsets.UTF_8);
        assertEquals(1, run("scoreboard", "--round", "1", "--frozen-at", "abc1234", "--write", existing.toString()));
        assertTrue(printed.strip().endsWith("round1.txt exists already and is not overwritten"), printed);
        assertEquals("kept\n", Files.readString(existing, StandardCharsets.UTF_8));
    }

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
        for (String name : RulePack.FILES) {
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

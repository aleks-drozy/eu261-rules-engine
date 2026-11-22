package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.CaseFile.CaseRow;
import rights.io.DataPaths;
import rights.model.Outcome;
import rights.report.CasesCommand;

/** The cases and check commands: their output and exit codes, on the shipped pack and on altered cases. */
class MainCasesTest {

    private String printed;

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
    }

    @Test
    void anUnknownCaseOrABadFlagIsBadUsage() {
        assertEquals(2, run("check", "--case", "C999"));
        assertEquals("check: unknown case id C999", printed.strip());
        assertEquals(2, run("check", "--case"));
        assertEquals(2, run("check", "--id", "C001"));
        assertEquals(2, run("check", "--case", "C001", "--verbose"));
        assertEquals(2, run("cases", "--all"));
        assertEquals(Main.USAGE, printed.strip());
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

    private int run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        printed = bytes.toString(StandardCharsets.UTF_8);
        return code;
    }
}

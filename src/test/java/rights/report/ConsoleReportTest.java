package rights.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.engine.GreatCircle;
import rights.engine.StandardBucketer;
import rights.io.DataPaths;
import rights.rules.ExactlyOneEvaluator;

/** The demo's golden structure with its sample block, and a demo run against a pack with one wrong amount. */
class ConsoleReportTest {

    @TempDir
    Path temp;

    private String printed;

    @Test
    void theDemoPrintsTheSevenPartsInOrderAndEndsWithTheReportPath() {
        assertEquals(0, demo(EngineFactory.standard(Path.of("")), Path.of(DataPaths.REPORT)), printed);
        List<String> lines = printed.lines().toList();
        assertTrue(lines.get(0).matches("EU261 Rules Engine \\| rule pack eu261-2004, [1-9][0-9]* table rows"
                + " \\| not legal advice, not a claims tool"), lines.get(0));
        int previous = 0;
        for (String part : List.of("| C001 ", "Worked cases: ", "Table check of rule pack ", "Planted bugs: ",
                "What-if: ", "report/index.html")) {
            int at = printed.indexOf("\n" + part, previous);
            assertTrue(at >= previous, "missing or out of order: " + part);
            previous = at + 1;
        }
        assertEquals("report/index.html", lines.get(lines.size() - 1));
        assertTrue(printed.matches("(?s).*\nWorked cases: (\\d+) ran, \\1 match\\R.*"), printed);
        assertTrue(printed.chars().allMatch(c -> c < 128), "the demo printed a character outside ASCII");
        List<String> sample = lines.stream().filter(line -> line.matches("\\| C\\d{3} .*")).toList();
        assertEquals(5, sample.size(), printed);
        for (String cell : List.of("| DUB -> MAD ", " km SHORT ", "| EUR 250 ", "| CP03 ", "| Art 7(1)(a)")) {
            assertTrue(sample.get(0).contains(cell), cell + " is missing from " + sample.get(0));
        }
    }

    @Test
    void aWrongAmountInThePackFailsTheDemoAndNamesTheChecksThatCaughtIt() {
        Engine standard = EngineFactory.standard(Path.of(""));
        Engine wrong = new Engine(standard.rulePack().withPatch("compensation.csv", "CP03", "amount_eur", "300"),
                standard.airports(), new GreatCircle(), new StandardBucketer(), new ExactlyOneEvaluator());
        Path page = temp.resolve("index.html");
        assertEquals(1, demo(wrong, page), printed);
        assertTrue(printed.contains("\nFAIL WC-C001: "), printed);
        assertTrue(printed.contains("| EUR 300 "), "the sample shows what the engine under test answers");
        assertFalse(printed.matches("(?s).*Worked cases: (\\d+) ran, \\1 match.*"), printed);
        assertTrue(Files.isRegularFile(page), "the page is written even when a check fails");
        assertTrue(printed.strip().endsWith(page.toString().replace('\\', '/')), printed);
    }

    private int demo(Engine engine, Path page) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = ConsoleReport.demo(engine, page, false, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        printed = bytes.toString(StandardCharsets.UTF_8);
        return code;
    }
}

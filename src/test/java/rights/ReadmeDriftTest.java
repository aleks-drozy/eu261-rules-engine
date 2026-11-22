package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import rights.io.DataPaths;

/**
 * The two generated blocks of README.md equal what the counts and sample commands print now, and the README
 * quotes the status statement of the rule pack word for word. DECISIONS.md M8.4 says how to refresh the blocks.
 */
class ReadmeDriftTest {

    @Test
    void theNumbersAndSampleBlocksEqualTheCommandOutput() throws IOException {
        String readme = Files.readString(Path.of(DataPaths.README), StandardCharsets.UTF_8);
        assertEquals(normalise(output("counts")), block(readme, "numbers"));
        assertEquals(normalise(output("sample")), block(readme, "sample"));
    }

    @Test
    void theReadmeQuotesTheStatusStatementOfThePack() throws IOException {
        String readme = Files.readString(Path.of(DataPaths.README), StandardCharsets.UTF_8);
        String statement = Files.readAllLines(Path.of(DataPaths.RULE_PACK_NOTES), StandardCharsets.UTF_8).get(0);
        assertTrue(readme.contains(statement), "README.md does not quote the first line of PACK.md");
    }

    /** The lines between the start and end markers, without the code fence lines around them. */
    private static String block(String readme, String name) {
        int start = readme.indexOf(name + ":start");
        int end = readme.indexOf(name + ":end");
        assertTrue(start >= 0 && end > start, "no " + name + ":start and " + name + ":end markers in README.md");
        String inside = readme.substring(readme.indexOf('\n', start) + 1, readme.lastIndexOf('\n', end));
        return normalise(inside.lines().filter(line -> !line.startsWith("```")).collect(Collectors.joining("\n")));
    }

    /** Line feeds only, no trailing spaces, no blank lines at either end. */
    private static String normalise(String text) {
        return text.lines().map(String::stripTrailing).collect(Collectors.joining("\n")).strip();
    }

    private static String output(String command) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertEquals(0, Main.run(new String[] {command}, new PrintStream(bytes, true, StandardCharsets.UTF_8)));
        return bytes.toString(StandardCharsets.UTF_8);
    }
}

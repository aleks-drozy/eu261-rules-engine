package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** demo, sample, counts and scoreboard exit 0, and their console output is ASCII only. */
class AsciiOutputTest {

    @Test
    void demoSampleCountsAndScoreboardPrintOnlyAscii() {
        for (String command : List.of("demo", "sample", "counts", "scoreboard")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            int code = Main.run(new String[] {command}, new PrintStream(bytes, true, StandardCharsets.UTF_8));
            String printed = bytes.toString(StandardCharsets.UTF_8);
            // A crash with an ASCII message would pass the check below, so the exit code is checked first.
            assertEquals(0, code, command + ": " + printed);
            assertFalse(printed.isBlank(), command);
            // With every ASCII character removed, what is left would print as ? or a stray byte on a Windows console.
            assertEquals("", printed.replaceAll("\\p{ASCII}", ""), command + " printed characters at or above 128");
        }
    }
}

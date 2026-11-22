package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The console output of demo, sample and counts is ASCII only. The planted-bug team adds scoreboard here. */
class AsciiOutputTest {

    @Test
    void demoSampleAndCountsPrintOnlyAscii() {
        for (String command : List.of("demo", "sample", "counts")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            Main.run(new String[] {command}, new PrintStream(bytes, true, StandardCharsets.UTF_8));
            String printed = bytes.toString(StandardCharsets.UTF_8);
            assertFalse(printed.isBlank(), command);
            // With every ASCII character removed, what is left would print as ? or a stray byte on a Windows console.
            assertEquals("", printed.replaceAll("\\p{ASCII}", ""), command + " printed characters at or above 128");
        }
    }
}

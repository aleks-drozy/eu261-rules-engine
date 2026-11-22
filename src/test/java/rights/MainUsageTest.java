package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import rights.report.Counts;
import rights.report.SampleOutput;

/** The command line: the two blocks the README copies, and exit 2 with the usage line for bad usage. */
class MainUsageTest {

    private String printed;

    @Test
    void countsAndSamplePrintTheirBlocksAndExitZero() {
        assertEquals(0, run("counts"));
        assertEquals(Counts.block(), printed);
        assertEquals(0, run("sample"));
        assertEquals(SampleOutput.block(), printed);
    }

    @Test
    void noCommandAnUnknownCommandOrABadFlagIsBadUsage() {
        List<String[]> bad = List.of(new String[] {}, new String[] {"nonsense"}, new String[] {"demo", "--opne"},
                new String[] {"demo", "--open", "extra"}, new String[] {"sample", "--all"},
                new String[] {"report", "index.html"}, new String[] {"counts", "--write"}, new String[] {"cases", "x"});
        for (String[] args : bad) {
            assertEquals(2, run(args), String.join(" ", args));
            assertEquals(Main.USAGE, printed.strip(), String.join(" ", args));
        }
    }

    private int run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        printed = bytes.toString(StandardCharsets.UTF_8);
        return code;
    }
}

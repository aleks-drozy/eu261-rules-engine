package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** No byte at or above 128 in any source or docs file outside the target, .git and report folders. */
class AsciiSourceTest {

    private static final List<String> TYPES = List.of(".java", ".md", ".yml", ".cmd", ".sh", ".py", ".properties",
            ".csv");
    private static final List<String> SKIPPED = List.of("target/", ".git/", "report/");

    @Test
    void everySourceAndDocsFileIsAscii() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        List<String> checked = new ArrayList<>();
        List<String> found = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path file : walk.filter(Files::isRegularFile).sorted().toList()) {
                String name = root.relativize(file).toString().replace('\\', '/');
                if (SKIPPED.stream().noneMatch(name::startsWith) && TYPES.stream().anyMatch(name::endsWith)) {
                    checked.add(name);
                    byte[] bytes = Files.readAllBytes(file);
                    IntStream.range(0, bytes.length).filter(i -> bytes[i] < 0).findFirst()
                            .ifPresent(i -> found.add(name + ": byte " + (bytes[i] & 0xFF) + " at offset " + i));
                }
            }
        }
        // Only the folders at the root are skipped. The Java package folder of the same name is still read.
        assertTrue(checked.contains("src/main/java/rights/report/Counts.java"), "rights/report was skipped");
        assertTrue(checked.contains("README.md") && checked.contains("cases/cases.csv"), checked.toString());
        assertEquals(List.of(), found);
    }
}

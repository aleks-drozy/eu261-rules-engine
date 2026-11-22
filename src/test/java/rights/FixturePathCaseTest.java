package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import rights.io.DataPaths;

/**
 * Every data path the code opens is spelled in the same letter case as the file on disk. Windows finds a file
 * whatever the case, Linux does not, so this test catches on Windows what would fail only on Linux.
 */
class FixturePathCaseTest {

    @Test
    void everyDataPathMatchesTheSpellingOnDisk() {
        for (String path : DataPaths.all()) {
            assertEquals(path, realSpelling(path));
        }
    }

    @Test
    void aPathWrittenInTheWrongCaseDoesNotMatch() {
        String wrong = DataPaths.CASES.toUpperCase(Locale.ROOT);
        assertNotEquals(wrong, realSpelling(wrong));
    }

    /** The spelling the file system gives, relative to the repo root with forward slashes. */
    private static String realSpelling(String path) {
        try {
            Path root = Path.of("").toAbsolutePath().toRealPath();
            return root.relativize(Path.of(path).toRealPath()).toString().replace('\\', '/');
        } catch (IOException e) {
            return "missing: " + path;
        }
    }
}

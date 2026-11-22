package rights;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import rights.io.DataPaths;

/** No prose sentence above the first "## " heading of README.md is over 25 words, and no JUnit test count. */
class ReadmeFirstScreenTest {

    private static final int MAX_WORDS = 25;
    /** A number such as 211 or 1,024 followed by "tests" or "JUnit tests", or the "Tests run:" line of Surefire. */
    private static final Pattern TEST_COUNT =
            Pattern.compile("(?i)\\b\\d+(,\\d{3})*\\s+(junit\\s+|unit\\s+)?tests?\\b|tests run:");

    @Test
    void theFirstScreenHasNoLongSentenceAndTheReadmeNoTestCount() throws IOException {
        assertEquals(List.of(), problems(Files.readString(Path.of(DataPaths.README), StandardCharsets.UTF_8)));
    }

    @Test
    void aLongSentenceAboveTheFirstHeadingAndATestCountAnywhereAreReported() {
        String text = "# Title\n" + "word ".repeat(25) + "end.\n```\n" + "code ".repeat(30) + "\n```\n<!-- x -->\n"
                + "## Later\n" + "word ".repeat(30) + "end. Round 2, tests added. All 211 JUnit tests pass.\n";
        assertEquals(List.of("26 words: " + "word ".repeat(25) + "end", "test count: 211 JUnit tests"), problems(text));
    }

    /** Sentences over the limit above the first "## " heading, then every test count in the whole file. */
    private static List<String> problems(String readme) {
        List<String> problems = new ArrayList<>();
        String firstScreen = readme.split("\n## ", 2)[0];
        // Code blocks, comments and headings are not prose. Each is replaced by a full stop so it ends a sentence.
        String prose = firstScreen.replaceAll("(?s)```.*?```|<!--.*?-->", ".").replaceAll("(?m)^#.*$", ".");
        for (String sentence : prose.split("[.!?](\\s|$)|\\n\\s*\\n")) {
            int words = sentence.isBlank() ? 0 : sentence.strip().split("\\s+").length;
            if (words > MAX_WORDS) {
                problems.add(words + " words: " + sentence.strip());
            }
        }
        Matcher count = TEST_COUNT.matcher(readme);
        while (count.find()) {
            problems.add("test count: " + count.group());
        }
        return problems;
    }
}

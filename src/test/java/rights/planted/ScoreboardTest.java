package rights.planted;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import rights.checks.CheckCatalogue;
import rights.report.PlantedSection;

/**
 * One test per planted bug: the status the scoreboard gives it now equals the status in the latest evidence file,
 * which PlantedSection reads (criterion 10). The scoreboard command prints these same rows.
 */
class ScoreboardTest {

    @TestFactory
    Stream<DynamicTest> eachBugHasTheStatusRecordedInTheLatestEvidenceFile() {
        Map<String, String> recorded = PlantedSection.lines(Path.of("")).stream()
                .filter(line -> line.matches("[DC]\\d\\d \\| .*"))
                .collect(Collectors.toMap(line -> line.split(" \\| ")[0], line -> line.split(" \\| ")[1]));
        assertEquals(PlantedCatalogue.all(Path.of("")).size(), recorded.size(), "bugs in the register and the file");
        return Scoreboard.run(CheckCatalogue.all(Path.of("")), PlantedCatalogue.all(Path.of(""))).stream()
                .map(row -> DynamicTest.dynamicTest(row.bugId(),
                        () -> assertEquals(recorded.get(row.bugId()), row.status(), row.line())));
    }
}

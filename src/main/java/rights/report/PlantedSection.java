package rights.report;

import java.nio.file.Path;
import java.util.List;

/**
 * The planted-bug part of the demo and of the HTML page. This is the seam for the planted-bug team: it replaces
 * the body of lines with the scoreboard rounds once round 1 has been run and recorded.
 */
public final class PlantedSection {

    private PlantedSection() {
    }

    public static List<String> lines(Path repoRoot) {
        return List.of("Planted bugs: no round has been run yet. Round 2 was cut at the size checkpoint.");
    }
}

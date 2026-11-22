package rights.report;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import rights.io.DataPaths;

/**
 * The planted-bug part of the demo and of the HTML page, read from the evidence files of the scoreboard rounds:
 * the totals of each round, then the bug lines of the latest round that has been run, survivors first as the
 * file has them. Each bug line is id | status | killing checks | predicted.
 */
public final class PlantedSection {

    /** The evidence file of each round, in order. */
    public static final List<String> ROUNDS = List.of(DataPaths.ROUND1, DataPaths.ROUND2);

    private PlantedSection() {
    }

    /** The totals line of a round is the first line that starts with "planted ". A file without one is unreadable. */
    public static List<String> lines(Path repoRoot) {
        List<String> lines = new ArrayList<>();
        List<String> latest = List.of();
        for (int i = 0; i < ROUNDS.size(); i++) {
            Path file = repoRoot.resolve(ROUNDS.get(i));
            String totals = "not run";
            if (Files.isRegularFile(file)) {
                latest = read(file);
                totals = latest.stream().filter(line -> line.startsWith("planted ")).findFirst().orElse("unreadable");
            }
            lines.add("Planted bugs: round " + (i + 1) + " (" + ROUNDS.get(i) + "): " + totals);
        }
        latest.stream().filter(line -> line.matches("[DC]\\d\\d \\| .*")).forEach(lines::add);
        return lines;
    }

    private static List<String> read(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + file.toString().replace('\\', '/'), e);
        }
    }
}

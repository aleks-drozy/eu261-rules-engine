package rights.report;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import rights.checks.Check;
import rights.checks.CheckCatalogue;
import rights.checks.Technique;
import rights.io.CaseFile;
import rights.io.Csv;
import rights.io.DataPaths;

/**
 * The numbers block printed by the counts command. Every figure is computed when it is called. It holds no
 * JUnit test count: this command runs without Maven and cannot know how many JUnit tests ran.
 */
public final class Counts {

    private Counts() {
    }

    /** The block for the repo in the current directory. The demo scripts change to the repo root first. */
    public static String block() {
        return block(Path.of(""));
    }

    /** The block for the repo at the given root. Lines end with a line feed on every operating system. */
    public static String block(Path repoRoot) {
        LineCounter.Totals t = LineCounter.count(repoRoot);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "Java lines (non-blank, non-comment, src/main plus src/test): %d in %d files (cap %d)",
                t.codeLines(), t.files(), LineCounter.MAX_TOTAL_LINES));
        sb.append('\n');
        sb.append(String.format(Locale.ROOT, "Longest line: %d characters at %s (limit %d)",
                t.longestLine(), t.longestLineAt(), LineCounter.MAX_LINE_LENGTH));
        sb.append('\n');
        sb.append(String.format(Locale.ROOT, "Largest class: %d lines in %s (limit %d)",
                t.largestClass(), t.largestClassFile(), LineCounter.MAX_CLASS_LINES));
        sb.append('\n');
        List<Check> checks = CheckCatalogue.all(repoRoot);
        sb.append("Checks in the catalogue: ").append(checks.size()).append(" (");
        for (Technique technique : Technique.values()) {
            long n = checks.stream().filter(check -> check.technique() == technique).count();
            String name = technique.name().toLowerCase(Locale.ROOT).replace('_', ' ');
            sb.append(technique.ordinal() == 0 ? "" : ", ").append(name).append(' ').append(n);
        }
        sb.append(")\n");
        sb.append("Worked cases: ").append(CaseFile.load(repoRoot.resolve(DataPaths.CASES)).size()).append('\n');
        // The planted-bug team writes the register. Until then there is no file and the count is 0.
        Path register = repoRoot.resolve(DataPaths.PLANTED_REGISTER);
        int planted = Files.isRegularFile(register) ? Csv.read(register).size() : 0;
        sb.append("Planted bugs registered: ").append(planted).append('\n');
        return sb.toString();
    }
}

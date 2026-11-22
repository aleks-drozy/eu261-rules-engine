package rights.planted;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rights.checks.Check;
import rights.checks.CheckRunner;
import rights.checks.Status;
import rights.engine.Engine;
import rights.planted.PlantedCatalogue.PlantedBug;

/**
 * Runs every check against every planted bug and scores the bug (spec section 6). CAUGHT: at least one check
 * returns FAIL. DID_NOT_RUN: nothing fails and at least one check returns ERROR. EQUIVALENT: every check passes
 * and the register marks the bug equivalent with a reason. SURVIVED: every check passes and there is no reason.
 */
public final class Scoreboard {

    static final List<String> STATUSES = List.of("CAUGHT", "SURVIVED", "DID_NOT_RUN", "EQUIVALENT");

    /** One bug's score. Its line is the format of the evidence files: id | status | killing checks | predicted. */
    public record ScoreRow(String bugId, String status, List<String> killingChecks, String predicted) {

        public String line() {
            String killers = killingChecks.isEmpty() ? "-" : String.join(" ", killingChecks);
            return bugId + " | " + status + " | " + killers + " | " + predicted;
        }
    }

    private Scoreboard() {
    }

    /** Each bug engine is built from the repo in the current directory, as the other commands do. */
    public static List<ScoreRow> run(List<Check> checks, List<PlantedBug> bugs) {
        List<ScoreRow> rows = new ArrayList<>();
        for (PlantedBug bug : bugs) {
            Engine engine = bug.build().apply(Path.of(""));
            List<String> killers = new ArrayList<>();
            boolean error = false;
            for (Check check : checks) {
                Status status = CheckRunner.run(check, engine).status();
                if (status == Status.FAIL) {
                    killers.add(check.id());
                }
                error = error || status == Status.ERROR;
            }
            rows.add(new ScoreRow(bug.id(), status(killers, error, bug), List.copyOf(killers), bug.predicted()));
        }
        return rows;
    }

    /** An ERROR outranks the register reason: a bug that makes the engine throw has changed an outcome. */
    private static String status(List<String> killers, boolean error, PlantedBug bug) {
        if (!killers.isEmpty()) {
            return "CAUGHT";
        }
        if (error) {
            return "DID_NOT_RUN";
        }
        return bug.equivalentReason().isBlank() ? "SURVIVED" : "EQUIVALENT";
    }

    /** The round as text: a header, the totals on the fourth line, then one line per bug, survivors first. */
    public static String text(String round, String frozenAt, int checkCount, List<ScoreRow> rows) {
        StringBuilder sb = new StringBuilder("Planted-bug scoreboard, round " + round + "\n");
        sb.append("Checks frozen at commit ").append(frozenAt).append('\n');
        sb.append("Each bug engine was run against the ").append(checkCount).append(" checks of the catalogue\n");
        sb.append("planted ").append(rows.size());
        for (String status : STATUSES) {
            long n = rows.stream().filter(row -> row.status().equals(status)).count();
            sb.append(", ").append(status.toLowerCase(Locale.ROOT).replace('_', ' ')).append(' ').append(n);
        }
        sb.append("\nbug | status | killing checks | predicted\n");
        rows.stream().filter(row -> row.status().equals("SURVIVED")).forEach(row -> sb.append(row.line() + "\n"));
        rows.stream().filter(row -> !row.status().equals("SURVIVED")).forEach(row -> sb.append(row.line() + "\n"));
        return sb.toString();
    }
}

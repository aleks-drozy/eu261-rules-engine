package rights;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import rights.checks.Check;
import rights.checks.CheckCatalogue;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.CaseFile.CaseRow;
import rights.io.DataPaths;
import rights.planted.PlantedCatalogue;
import rights.planted.Scoreboard;
import rights.report.AuditCommand;
import rights.report.CasesCommand;
import rights.report.ConsoleReport;
import rights.report.Counts;
import rights.report.HtmlReport;
import rights.report.SampleOutput;
import rights.rules.RulePack;
import rights.rules.RulePackException;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String USAGE = "usage: demo [--open] | sample | report | counts | audit [--pack <dir>] | cases"
            + " | check --case <id> [--explain] | scoreboard [--round N --frozen-at <hash> --write <file>]";

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out);
        System.out.flush();
        if (code != 0) {
            System.exit(code);
        }
    }

    /** Runs one command and returns the exit code: 0 success, 1 failed check, 2 bad usage. */
    static int run(String[] args, PrintStream out) {
        if (args.length == 0) {
            out.println(USAGE);
            return 2;
        }
        boolean alone = args.length == 1;
        boolean open = args.length == 2 && args[1].equals("--open");
        boolean demo = args[0].equals("demo") && (alone || open);
        if (demo || alone && (args[0].equals("sample") || args[0].equals("report"))) {
            return show(args[0], open, out);
        }
        if (args[0].equals("counts") && alone) {
            return counts(out);
        }
        if (args[0].equals("audit")) {
            return audit(args, out);
        }
        if (args[0].equals("scoreboard")) {
            return scoreboard(args, out);
        }
        if (args[0].equals("cases") && args.length == 1) {
            return cases(null, false, out);
        }
        boolean explain = args.length == 4 && args[3].equals("--explain");
        if (args[0].equals("check") && args.length >= 3 && args[1].equals("--case") && (args.length == 3 || explain)) {
            return cases(args[2], explain, out);
        }
        out.println(USAGE);
        return 2;
    }

    /** audit checks the shipped rule pack. audit --pack <dir> checks another pack folder. */
    private static int audit(String[] args, PrintStream out) {
        String dir = DataPaths.RULE_PACK;
        if (args.length == 3 && args[1].equals("--pack")) {
            dir = args[2];
        } else if (args.length != 1) {
            out.println(USAGE);
            return 2;
        }
        try {
            return AuditCommand.run(RulePack.load(Path.of(dir)), out);
        } catch (RulePackException e) {
            out.println("audit: the rule pack cannot be loaded: " + e.getMessage());
            return 1;
        }
    }

    /** Prints the scoreboard. With --round, --frozen-at and --write, in that order, it also writes it to the file. */
    private static int scoreboard(String[] args, PrintStream out) {
        boolean write = args.length == 7 && args[1].equals("--round") && args[3].equals("--frozen-at")
                && args[5].equals("--write");
        if (args.length != 1 && !write) {
            out.println(USAGE);
            return 2;
        }
        try {
            List<Check> checks = CheckCatalogue.all(Path.of(""));
            List<Scoreboard.ScoreRow> rows = Scoreboard.run(checks, PlantedCatalogue.all(Path.of("")));
            String text = Scoreboard.text(write ? args[2] : "not recorded", write ? args[4] : "not given",
                    checks.size(), rows);
            out.print(text);
            if (write) {
                Files.writeString(Path.of(args[6]), text, StandardCharsets.UTF_8);
                out.println("Written to " + args[6].replace('\\', '/'));
            }
            return 0;
        } catch (IOException | RuntimeException e) {
            out.println("scoreboard: " + String.valueOf(e.getMessage()).replace('\\', '/'));
            return 1;
        }
    }

    /** Runs every worked case, or only the one with this id when it is not null. */
    private static int cases(String id, boolean explain, PrintStream out) {
        try {
            Engine engine = EngineFactory.standard(Path.of(""));
            List<CaseRow> cases = CaseFile.load(Path.of(DataPaths.CASES));
            if (id == null) {
                return CasesCommand.runAll(engine, cases, out);
            }
            return CasesCommand.checkOne(engine, cases, id, explain, out);
        } catch (RuntimeException e) {
            out.println("cases: " + e.getMessage());
            return 1;
        }
    }

    /** demo, sample and report. A data file that cannot be read, or a page that cannot be written, gives 1. */
    private static int show(String command, boolean open, PrintStream out) {
        try {
            Path page = Path.of(DataPaths.REPORT);
            if (command.equals("demo")) {
                return ConsoleReport.demo(EngineFactory.standard(Path.of("")), page, open, out);
            }
            if (command.equals("report")) {
                HtmlReport.write(page);
                out.println(DataPaths.REPORT);
            } else {
                out.print(SampleOutput.block());
            }
            return 0;
        } catch (RuntimeException e) {
            out.println(command + ": " + String.valueOf(e.getMessage()).replace('\\', '/'));
            return 1;
        }
    }

    private static int counts(PrintStream out) {
        try {
            out.print(Counts.block());
            return 0;
        } catch (UncheckedIOException e) {
            out.println("counts: " + e.getMessage().replace('\\', '/') + " (run it from the repo root)");
            return 1;
        }
    }
}

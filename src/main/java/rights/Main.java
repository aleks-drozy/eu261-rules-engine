package rights;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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
        String command = args.length == 0 ? "" : args[0];
        boolean alone = args.length == 1;
        return switch (command) {
            case "demo" -> alone || (args.length == 2 && args[1].equals("--open")) ? show(command, !alone, out)
                    : usage(out);
            case "sample", "report" -> alone ? show(command, false, out) : usage(out);
            case "counts" -> alone ? counts(out) : usage(out);
            case "cases" -> alone ? cases(null, false, out) : usage(out);
            case "check" -> check(args, out);
            case "audit" -> audit(args, out);
            case "scoreboard" -> scoreboard(args, out);
            default -> usage(out);
        };
    }

    private static int usage(PrintStream out) {
        out.println(USAGE);
        return 2;
    }

    /** check --case <id>, with --explain as an optional last flag. */
    private static int check(String[] args, PrintStream out) {
        boolean explain = args.length == 4 && args[3].equals("--explain");
        if (args.length >= 3 && args[1].equals("--case") && (args.length == 3 || explain)) {
            return cases(args[2], explain, out);
        }
        return usage(out);
    }

    /** audit checks the shipped rule pack. audit --pack <dir> checks another pack folder. */
    private static int audit(String[] args, PrintStream out) {
        boolean pack = args.length == 3 && args[1].equals("--pack");
        if (!pack && args.length != 1) {
            return usage(out);
        }
        try {
            return AuditCommand.run(RulePack.load(Path.of(pack ? args[2] : DataPaths.RULE_PACK)), out);
        } catch (InvalidPathException e) {
            return usage(out);
        } catch (RulePackException e) {
            out.println("audit: the rule pack cannot be loaded: " + e.getMessage());
            return 1;
        }
    }

    /**
     * Prints the scoreboard. With --round, --frozen-at and --write, in that order, it also writes it to a new
     * file, and a file that exists already is refused before anything runs. The round and the hash are written
     * into the file, so the round must be a number with at most one letter after it, and the hash 7 to 40
     * lowercase hex digits. Anything else is bad usage.
     */
    private static int scoreboard(String[] args, PrintStream out) {
        boolean write = args.length == 7 && args[1].equals("--round") && args[2].matches("\\d+[a-z]?")
                && args[3].equals("--frozen-at") && args[4].matches("[0-9a-f]{7,40}") && args[5].equals("--write");
        if (args.length != 1 && !write) {
            return usage(out);
        }
        try {
            Path file = write ? Path.of(args[6]) : null;
            if (write && Files.exists(file)) {
                out.println("scoreboard: " + args[6].replace('\\', '/') + " exists already and is not overwritten");
                return 1;
            }
            List<Check> checks = CheckCatalogue.all(Path.of(""));
            List<Scoreboard.ScoreRow> rows = Scoreboard.run(checks, PlantedCatalogue.all(Path.of("")));
            String text = Scoreboard.text(write ? args[2] : "not recorded", write ? args[4] : "not given",
                    checks.size(), rows);
            out.print(text);
            if (write) {
                Files.writeString(file, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                out.println("Written to " + args[6].replace('\\', '/'));
            }
            return 0;
        } catch (InvalidPathException e) {
            return usage(out);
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

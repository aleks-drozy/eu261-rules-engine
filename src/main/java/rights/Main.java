package rights;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import rights.io.DataPaths;
import rights.report.AuditCommand;
import rights.report.Counts;
import rights.rules.RulePack;
import rights.rules.RulePackException;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String DEMO_LINE = "EU261 Rules Engine skeleton: build and demo wiring only, no rules yet.";
    static final String USAGE = "usage: demo | counts | audit [--pack <dir>]";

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
        if (args[0].equals("demo")) {
            out.println(DEMO_LINE);
            return 0;
        }
        if (args[0].equals("counts")) {
            return counts(out);
        }
        if (args[0].equals("audit")) {
            return audit(args, out);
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

package rights;

import java.io.PrintStream;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String DEMO_LINE = "EU261 Rules Engine skeleton: build and demo wiring only, no rules yet.";
    static final String USAGE = "usage: demo";

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out);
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
        out.println(USAGE);
        return 2;
    }
}

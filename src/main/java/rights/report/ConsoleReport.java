package rights.report;

import java.awt.Desktop;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import rights.checks.Check;
import rights.checks.CheckCatalogue;
import rights.checks.CheckResult;
import rights.checks.CheckRunner;
import rights.checks.Status;
import rights.checks.Technique;
import rights.engine.Engine;

/** The demo: the seven parts of the spec's demo section, in order. Every figure is worked out by this run. */
public final class ConsoleReport {

    static final String WHAT_IF_LINE =
            "What-if: not built. The HYPOTHETICAL pack was cut at the size checkpoint (DECISIONS.md G2).";

    private ConsoleReport() {
    }

    /**
     * Prints the demo for the engine given and writes the HTML page. Exit 0 when every check passes and every
     * table is clean. The console shows that engine's answers. The page always shows the shipped engine's
     * (HtmlReport.write), so with any other engine the two differ.
     */
    public static int demo(Engine engine, Path page, boolean open, PrintStream out) {
        out.println("EU261 Rules Engine | rule pack " + engine.rulePack().name() + ", " + engine.rulePack().rowCount()
                + " table rows | not legal advice, not a claims tool");
        out.println();
        out.println("Sample of the worked cases, as the engine decides them");
        out.print(SampleOutput.block(engine));
        out.println();
        boolean passed = runChecks(engine, out);
        out.println();
        passed = AuditCommand.run(engine.rulePack(), out) == 0 && passed;
        out.println();
        PlantedSection.lines(Path.of("")).forEach(out::println);
        out.println();
        out.println(WHAT_IF_LINE);
        out.println();
        HtmlReport.write(page);
        if (open) {
            openInBrowser(page, out);
        }
        out.println("HTML report (demo --open also opens it in a browser):");
        out.println(page.toString().replace('\\', '/'));
        return passed ? 0 : 1;
    }

    /** Runs the whole catalogue through CheckRunner. Each check that does not pass is printed with its id. */
    private static boolean runChecks(Engine engine, PrintStream out) {
        out.println("Checks: the worked cases, then the boundary, property, table and time checks");
        List<Check> checks = CheckCatalogue.all(Path.of(""));
        int passed = 0;
        int cases = 0;
        int casesMatching = 0;
        for (Check check : checks) {
            CheckResult result = CheckRunner.run(check, engine);
            boolean pass = result.status() == Status.PASS;
            passed += pass ? 1 : 0;
            if (check.technique() == Technique.WORKED_CASE) {
                cases++;
                casesMatching += pass ? 1 : 0;
            }
            if (!pass) {
                out.println(result.status() + " " + check.id() + ": " + result.message());
            }
        }
        out.println("Worked cases: " + cases + " ran, " + casesMatching + " match");
        out.println("All checks: " + checks.size() + " ran, " + passed + " PASS");
        return passed == checks.size();
    }

    private static void openInBrowser(Path page, PrintStream out) {
        try {
            Desktop.getDesktop().browse(page.toAbsolutePath().toUri());
        } catch (IOException | UnsupportedOperationException e) {
            out.println("No browser could be opened here (" + e.getClass().getSimpleName() + ").");
        }
    }
}

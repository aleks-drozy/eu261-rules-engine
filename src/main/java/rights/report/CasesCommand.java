package rights.report;

import java.io.PrintStream;
import java.util.List;
import rights.engine.Engine;
import rights.engine.Explain;
import rights.io.CaseFile.CaseRow;
import rights.model.Outcome;

/** The cases and check commands: run worked cases through an engine and compare with the expected answers. */
public final class CasesCommand {

    private CasesCommand() {
    }

    /** Prints one line per case that does not match, then the totals. Exit 0 only when every case matches. */
    public static int runAll(Engine engine, List<CaseRow> cases, PrintStream out) {
        int matching = 0;
        for (CaseRow row : cases) {
            try {
                Outcome actual = engine.decide(row.facts());
                if (row.matches(actual)) {
                    matching++;
                } else {
                    out.println("MISMATCH " + row.facts().id() + ": expected " + answer(row.expected())
                            + ", engine " + answer(actual));
                }
            } catch (RuntimeException e) {
                out.println("ERROR " + row.facts().id() + ": " + e.getMessage());
            }
        }
        out.println("Worked cases: " + cases.size() + " ran, " + matching + " match");
        if (matching != cases.size()) {
            out.println("FAIL: " + (cases.size() - matching) + " cases do not match");
            return 1;
        }
        out.println("PASS: all worked cases match");
        return 0;
    }

    /** One case, with the explain text if asked. Exit 1 on a mismatch, 2 on an unknown case id. */
    public static int checkOne(Engine engine, List<CaseRow> cases, String id, boolean explain, PrintStream out) {
        for (CaseRow row : cases) {
            if (row.facts().id().equals(id)) {
                Outcome actual = engine.decide(row.facts());
                out.println("Case " + id + " expected: " + answer(row.expected()));
                out.println("Case " + id + " engine:   " + answer(actual));
                if (explain) {
                    out.print(new Explain(engine).format(row.facts(), actual));
                }
                out.println(row.matches(actual) ? "PASS" : "FAIL: the engine and the case differ");
                return row.matches(actual) ? 0 : 1;
            }
        }
        out.println("check: unknown case id " + id);
        return 2;
    }

    /** The four answers a case file can state, on one line. */
    static String answer(Outcome o) {
        return "in scope " + (o.inScope() ? "Y" : "N") + ", EUR " + o.compensationEur() + ", care " + o.care()
                + ", refund " + o.refund();
    }
}

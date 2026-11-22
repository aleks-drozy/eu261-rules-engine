package rights.report;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import rights.rules.DecisionTable;
import rights.rules.RulePack;
import rights.rules.TableAudit;
import rights.rules.TableAudit.AuditResult;
import rights.rules.TableAudit.Overlap;

/** The audit command: checks every table of a rule pack for gaps and overlaps and prints what it found. */
public final class AuditCommand {

    /** A broken table can have hundreds of gaps. Only this many of each kind are printed per table. */
    static final int MAX_SHOWN = 10;

    private AuditCommand() {
    }

    /** Prints one line per table, then the problems. Returns 0 when every table is clean and 1 otherwise. */
    public static int run(RulePack pack, PrintStream out) {
        out.println("Table check of rule pack " + pack.name());
        boolean clean = true;
        for (DecisionTable table : pack.tables()) {
            AuditResult result = TableAudit.audit(table);
            out.println(String.format(Locale.ROOT, "%s: %d combinations checked, gaps %d, overlaps %d",
                    table.name(), result.combinations(), result.gaps().size(), result.overlaps().size()));
            printGaps(result.gaps(), out);
            printOverlaps(result.overlaps(), out);
            clean = clean && result.clean();
        }
        out.println(clean ? "PASS: no gap and no overlap in any table" : "FAIL: at least one gap or overlap");
        return clean ? 0 : 1;
    }

    private static void printGaps(List<Map<String, String>> gaps, PrintStream out) {
        for (int i = 0; i < gaps.size() && i < MAX_SHOWN; i++) {
            out.println("  gap: no row matches " + shown(gaps.get(i)));
        }
        printRest(gaps.size(), "gaps", out);
    }

    private static void printOverlaps(List<Overlap> overlaps, PrintStream out) {
        for (int i = 0; i < overlaps.size() && i < MAX_SHOWN; i++) {
            Overlap overlap = overlaps.get(i);
            out.println("  overlap: rows " + overlap.firstRowId() + " and " + overlap.secondRowId()
                    + " both match " + shown(overlap.combination()));
        }
        printRest(overlaps.size(), "overlaps", out);
    }

    private static void printRest(int found, String kind, PrintStream out) {
        if (found > MAX_SHOWN) {
            out.println("  ... and " + (found - MAX_SHOWN) + " more " + kind);
        }
    }

    /** A combination as column=value pairs in column order, for example event=DELAY, band=SHORT. */
    private static String shown(Map<String, String> combination) {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, String> cell : combination.entrySet()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(cell.getKey()).append('=').append(cell.getValue());
        }
        return text.toString();
    }
}

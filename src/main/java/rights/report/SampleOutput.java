package rights.report;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.CaseFile.CaseRow;
import rights.io.DataPaths;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Fired;
import rights.model.Outcome;
import rights.rules.TableSchemas;

/** The case table shown by the demo and the sample command: a few worked cases as the engine decides them. */
public final class SampleOutput {

    /** Five cases picked to show each band, a cancellation and an out of scope flight. C001 is Dublin to Madrid. */
    static final List<String> SAMPLE_IDS = List.of("C001", "C022", "C028", "C044", "C037");
    static final List<String> HEADER = List.of("case", "route", "distance", "event", "key fact", "compensation",
            "care", "refund", "row", "article");

    private SampleOutput() {
    }

    /** The sample table for the shipped engine, read from the repo in the current directory. */
    public static String block() {
        return block(EngineFactory.standard(Path.of("")));
    }

    public static String block(Engine engine) {
        List<CaseRow> cases = CaseFile.load(Path.of(DataPaths.CASES));
        return table(HEADER, rows(engine, cases.stream().filter(c -> SAMPLE_IDS.contains(c.facts().id())).toList()));
    }

    /** One row per case with the columns of HEADER. The row shown is the compensation row, or the scope row. */
    static List<List<String>> rows(Engine engine, List<CaseRow> cases) {
        List<List<String>> rows = new ArrayList<>();
        for (CaseRow row : cases) {
            CaseFacts f = row.facts();
            Outcome o = engine.decide(f);
            // The trail is in table order: scope, then compensation. Out of scope stops after the scope row.
            Fired shown = o.trail().get(o.inScope() ? 1 : 0);
            String distance = String.format(Locale.ROOT, "%.1f km %s", o.distanceKm(),
                    engine.buckets(f).get(TableSchemas.BAND));
            rows.add(List.of(f.id(), f.origin() + " -> " + f.destination(), distance, f.event().toString(),
                    keyFact(f), "EUR " + o.compensationEur(), o.care().toString(), o.refund().toString(),
                    shown.rowId(), shown.article()));
        }
        return rows;
    }

    /** The arrival delay of a delayed flight (minus when it landed early), or the notice of a cancelled one. */
    static String keyFact(CaseFacts f) {
        String fact = "notice " + f.noticeDays() + " days";
        if (f.event() == EventType.DELAY) {
            long late = Duration.between(f.schedArr(), f.actualArr()).toMinutes();
            long size = Math.abs(late);
            fact = String.format(Locale.ROOT, "arrival %s%dh%02d", late < 0 ? "-" : "+", size / 60, size % 60);
        }
        return f.extraordinary() ? fact + ", extraordinary" : fact;
    }

    /** A plain text table drawn with |, - and +, one line per row, lines ending with a line feed. */
    static String table(List<String> header, List<List<String>> rows) {
        List<List<String>> all = new ArrayList<>(List.of(header));
        all.addAll(rows);
        int[] widths = new int[header.size()];
        for (List<String> row : all) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }
        StringBuilder text = new StringBuilder();
        for (int r = 0; r < all.size(); r++) {
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < widths.length; i++) {
                String cell = all.get(r).get(i);
                line.append("| ").append(cell).append(" ".repeat(widths[i] + 1 - cell.length()));
            }
            text.append(line).append("|\n");
            if (r == 0) {
                // The rule under the header: each bar becomes a plus and every other character a dash.
                text.append(line.toString().replaceAll("[^|]", "-").replace('|', '+')).append("+\n");
            }
        }
        return text.toString();
    }
}

package rights.engine;

import java.util.Locale;
import rights.model.CaseFacts;
import rights.model.Fired;
import rights.model.Outcome;
import rights.rules.TableSchemas;

/**
 * The explain text for one decided case: the route, the distance and band, every table row used with its
 * article and note, and the answer. ASCII only. The band is not part of an outcome, so it is asked of the
 * engine that decided the case.
 */
public final class Explain {

    private final Engine engine;

    public Explain(Engine engine) {
        this.engine = engine;
    }

    /** Lines end with a line feed on every operating system. */
    public String format(CaseFacts f, Outcome o) {
        StringBuilder text = new StringBuilder();
        line(text, "Case " + f.id() + ": " + f.event() + " " + f.origin() + " -> " + f.destination());
        String band = engine.buckets(f).get(TableSchemas.BAND);
        line(text, String.format(Locale.ROOT, "Distance %.1f km, band %s", o.distanceKm(), band));
        for (Fired fired : o.trail()) {
            line(text, fired.table() + " row " + fired.rowId() + ": " + fired.article());
            line(text, "  " + fired.note());
        }
        line(text, "In scope: " + (o.inScope() ? "yes" : "no"));
        line(text, "Compensation: EUR " + o.compensationEur());
        line(text, "Care: " + o.care());
        line(text, "Refund: " + o.refund());
        return text.toString();
    }

    /** Any character outside ASCII in the data is written as a backslash-u escape. */
    private static void line(StringBuilder text, String line) {
        for (char c : line.toCharArray()) {
            if (c < 128) {
                text.append(c);
            } else {
                text.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
            }
        }
        text.append('\n');
    }
}

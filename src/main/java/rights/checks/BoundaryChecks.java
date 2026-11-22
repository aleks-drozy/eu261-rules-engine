package rights.checks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rights.model.CaseFacts;
import rights.model.Care;
import rights.model.Refund;

/**
 * Two checks per threshold: one exactly on the line and one just past it on the other side. The expected
 * answers are written here, read from the regulation and the rulings, and not from the engine's own pack, so
 * a changed number in a rule file makes a check fail. Distances are injected, so the band never depends on
 * the Earth radius.
 */
final class BoundaryChecks {

    private static final double SHORT = 1000.0;
    private static final double MEDIUM = 2000.0;
    private static final double LONG = 6000.0;
    private static final Care NO_CARE = Care.NONE;
    private static final Care MEALS = Care.MEALS_AND_CALLS;
    private static final Refund NO_REFUND = Refund.NONE;

    private BoundaryChecks() {
    }

    static List<Check> all() {
        List<Check> c = new ArrayList<>();
        late(c, "band_short_max_km", "1500 km is SHORT", 1500.0, 200, 200, 250, MEALS, NO_REFUND);
        late(c, "band_short_max_km", "1500.1 km is MEDIUM", 1500.1, 200, 200, 400, MEALS, NO_REFUND);
        late(c, "band_medium_max_km", "3500 km is MEDIUM", 3500.0, 270, 270, 400, MEALS, NO_REFUND);
        late(c, "band_medium_max_km", "3500.1 km is LONG", 3500.1, 270, 270, 600, MEALS, NO_REFUND);
        late(c, "comp_delay_min", "SHORT, arrival 2h59 late", SHORT, 0, 179, 0, NO_CARE, NO_REFUND);
        late(c, "comp_delay_min", "SHORT, arrival 3h00 late", SHORT, 0, 180, 250, NO_CARE, NO_REFUND);
        late(c, "comp_delay_full_long_min", "LONG, arrival 3h59 late", LONG, 0, 239, 300, NO_CARE, NO_REFUND);
        late(c, "comp_delay_full_long_min", "LONG, arrival 4h00 late", LONG, 0, 240, 600, NO_CARE, NO_REFUND);
        late(c, "care_delay_short_min", "SHORT, departure 1h59 late", SHORT, 119, 0, 0, NO_CARE, NO_REFUND);
        late(c, "care_delay_short_min", "SHORT, departure 2h00 late", SHORT, 120, 0, 0, MEALS, NO_REFUND);
        late(c, "care_delay_medium_min", "MEDIUM, departure 2h59 late", MEDIUM, 179, 0, 0, NO_CARE, NO_REFUND);
        late(c, "care_delay_medium_min", "MEDIUM, departure 3h00 late", MEDIUM, 180, 0, 0, MEALS, NO_REFUND);
        late(c, "care_delay_long_min", "LONG, departure 3h59 late", LONG, 239, 0, 0, NO_CARE, NO_REFUND);
        late(c, "care_delay_long_min", "LONG, departure 4h00 late", LONG, 240, 0, 0, MEALS, NO_REFUND);
        late(c, "refund_delay_min", "SHORT, departure 4h59 late", SHORT, 299, 0, 0, MEALS, NO_REFUND);
        late(c, "refund_delay_min", "SHORT, departure 5h00 late", SHORT, 300, 0, 0, MEALS, Refund.REFUND);
        cancel(c, "notice_full_days", "13 days notice, not re-routed", SHORT, 13, null, 250);
        cancel(c, "notice_full_days", "14 days notice, not re-routed", SHORT, 14, null, 0);
        cancel(c, "notice_mid_days", "6 days notice, re-routed 1h30 earlier", SHORT, 6, -90, 125);
        cancel(c, "notice_mid_days", "7 days notice, re-routed 1h30 earlier", SHORT, 7, -90, 0);
        cancel(c, "reroute_mid_early_max", "10 days notice, re-routed 2h00 earlier", SHORT, 10, -120, 0);
        cancel(c, "reroute_mid_early_max", "10 days notice, re-routed 2h01 earlier", SHORT, 10, -121, 125);
        cancel(c, "reroute_mid_late_lt", "10 days notice, re-routed 3h59 later", SHORT, 10, 239, 0);
        cancel(c, "reroute_mid_late_lt", "10 days notice, re-routed 4h00 later", SHORT, 10, 240, 250);
        cancel(c, "reroute_short_early_max", "3 days notice, re-routed 1h00 earlier", SHORT, 3, -60, 0);
        cancel(c, "reroute_short_early_max", "3 days notice, re-routed 1h01 earlier", SHORT, 3, -61, 125);
        cancel(c, "reroute_short_late_lt", "LONG, 3 days notice, re-routed 1h59 later", LONG, 3, 119, 0);
        cancel(c, "reroute_short_late_lt", "LONG, 3 days notice, re-routed 2h00 later", LONG, 3, 120, 300);
        cancel(c, "reduction_short_max", "SHORT, re-routed arrival 2h00 late", SHORT, 3, 120, 125);
        cancel(c, "reduction_short_max", "SHORT, re-routed arrival 2h01 late", SHORT, 3, 121, 250);
        cancel(c, "reduction_medium_max", "MEDIUM, re-routed arrival 3h00 late", MEDIUM, 3, 180, 200);
        cancel(c, "reduction_medium_max", "MEDIUM, re-routed arrival 3h01 late", MEDIUM, 3, 181, 400);
        cancel(c, "reduction_long_max", "LONG, re-routed arrival 4h00 late", LONG, 3, 240, 300);
        cancel(c, "reduction_long_max", "LONG, re-routed arrival 4h01 late", LONG, 3, 241, 600);
        return c;
    }

    private static void late(List<Check> checks, String threshold, String what, double km, int depLate,
            int arrLate, int eur, Care care, Refund refund) {
        add(checks, threshold, what, Flights.delay(km, depLate, arrLate), eur, care, refund);
    }

    /** Every cancellation here gives meals and calls (not overnight) and the choice of refund or re-routing. */
    private static void cancel(List<Check> checks, String threshold, String what, double km, int notice,
            Integer shift, int eur) {
        add(checks, threshold, what, Flights.cancelled(km, notice, shift), eur, MEALS, Refund.REFUND_OR_REROUTE);
    }

    private static void add(List<Check> checks, String threshold, String what, CaseFacts f, int eur, Care care,
            Refund refund) {
        String id = String.format(Locale.ROOT, "BV-%02d", checks.size() + 1);
        checks.add(new Check(id, Technique.BOUNDARY, "thresholds/" + threshold,
                engine -> Flights.compare(engine, threshold + ", " + what, f, Flights.owed(eur, care, refund))));
    }
}

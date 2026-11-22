package rights.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import rights.io.AirportTable;
import rights.io.DataPaths;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.rules.DecisionTable;
import rights.rules.RulePack;
import rights.rules.Thresholds;

/** Each cut point is read from the shipped pack and tried one minute, one day or 0.1 km either side. */
class StandardBucketerTest {

    private static final OffsetDateTime DEP = OffsetDateTime.parse("2025-05-13T10:00+01:00");
    private static final OffsetDateTime ARR = OffsetDateTime.parse("2025-05-13T13:45+02:00");

    private final RulePack pack = RulePack.load(Path.of(DataPaths.RULE_PACK));
    private final Thresholds t = pack.thresholds();
    private final AirportTable airports = AirportTable.load(Path.of(DataPaths.AIRPORTS));
    private final StandardBucketer bucketer = new StandardBucketer();
    private final int shortKm = t.km("band_short_max_km");

    @Test
    void theBandFollowsTheKmLimitsAndBothEndsInTheZoneIsNeverLong() {
        int mediumKm = t.km("band_medium_max_km");
        assertEquals("SHORT", band("DUB", "MAD", shortKm));
        assertEquals("MEDIUM", band("DUB", "MAD", shortKm + 0.1));
        assertEquals("MEDIUM", band("FRA", "JFK", mediumKm));
        assertEquals("LONG", band("FRA", "JFK", mediumKm + 0.1));
        assertEquals("MEDIUM", band("DUB", "MAD", mediumKm + 0.1));
    }

    @Test
    void delayBucketsChangeExactlyOnTheLineAndAreWorkedOutOnInstants() {
        int comp = t.minutes("comp_delay_min");
        int full = t.minutes("comp_delay_full_long_min");
        assertEquals("LT_3H", delay(DEP, 0, comp - 1).get("delay_bucket"));
        assertEquals("3H_TO_LT_4H", delay(DEP, 0, comp).get("delay_bucket"));
        assertEquals("3H_TO_LT_4H", delay(DEP, 0, full - 1).get("delay_bucket"));
        assertEquals("GE_4H", delay(DEP, 0, full).get("delay_bucket"));
        int care = t.minutes("care_delay_short_min");
        int refund = t.minutes("refund_delay_min");
        assertEquals("LT_2H", delay(DEP, care - 1, 0).get("dep_delay_bucket"));
        assertEquals("2H_TO_LT_3H", delay(DEP, care, 0).get("dep_delay_bucket"));
        assertEquals("N", delay(DEP, refund - 1, 0).get("dep_delay_ge_5h"));
        assertEquals("Y", delay(DEP, refund, 0).get("dep_delay_ge_5h"));
        // The same arrival instant written at another offset. Local clock arithmetic would see another delay.
        OffsetDateTime late = ARR.plusMinutes(comp).withOffsetSameInstant(ZoneOffset.ofHours(-5));
        CaseFacts shifted = new CaseFacts("T", EventType.DELAY, "DUB", "MAD", true, DEP, DEP, ARR, late, null,
                null, null, false, null);
        assertEquals("3H_TO_LT_4H", bucketer.buckets(shifted, t, shortKm, airports).get("delay_bucket"));
    }

    @Test
    void overnightIsALaterLocalDateOnEitherSideOfMidnight() {
        OffsetDateTime evening = OffsetDateTime.parse("2025-05-13T21:00+01:00");
        assertEquals("N", delay(evening, 179, 0).get("overnight"));
        assertEquals("Y", delay(evening, 180, 0).get("overnight"));
        // Review findings of 2026-11-22. A new departure written in UTC is read at the scheduled offset (I7).
        assertEquals("Y", leaving("2025-05-13T21:00+01:00", "2025-05-13T23:45Z").get("overnight"));
        assertEquals("N", leaving("2025-06-10T19:00-04:00", "2025-06-11T03:30Z").get("overnight"));
        // A gap with seconds in it is refused, not cut to whole minutes, which would let 2h00m30s pass as 2h00.
        assertThrows(IllegalArgumentException.class, () -> leaving("2025-05-13T10:00Z", "2025-05-13T12:00:30Z"));
    }

    @Test
    void noticeAndTheReroutingWindowFollowTheirThresholds() {
        int full = t.days("notice_full_days");
        int mid = t.days("notice_mid_days");
        assertEquals("GE_14D", cancelled(full, 0, 0).get("notice_bucket"));
        assertEquals("D7_TO_13", cancelled(full - 1, 0, 0).get("notice_bucket"));
        assertEquals("D7_TO_13", cancelled(mid, 0, 0).get("notice_bucket"));
        assertEquals("LT_7D", cancelled(mid - 1, 0, 0).get("notice_bucket"));
        int early = t.minutes("reroute_short_early_max");
        int lateLimit = t.minutes("reroute_short_late_lt");
        assertEquals("Y", cancelled(0, -early, lateLimit - 1).get("reroute_exempt"));
        assertEquals("N", cancelled(0, -early - 1, 0).get("reroute_exempt"));
        assertEquals("N", cancelled(0, 0, lateLimit).get("reroute_exempt"));
        int reduction = t.minutes("reduction_short_max");
        assertEquals("Y", cancelled(0, 0, reduction).get("reroute_reduction"));
        assertEquals("N", cancelled(0, 0, reduction + 1).get("reroute_reduction"));
    }

    @Test
    void everyConditionColumnOfEveryTableGetsAnAllowedValueForBothEvents() {
        for (Map<String, String> buckets : List.of(delay(DEP, 0, 0), cancelled(20, 0, 0))) {
            for (DecisionTable table : pack.tables()) {
                assertEquals(table.columns().size(), table.bucketsFor(buckets).size(), table.name());
            }
        }
    }

    @Test
    void aCutPointIsReadFromTheThresholdsSoAPatchedPackMovesIt() {
        Thresholds patched = pack.withPatch("thresholds.csv", "comp_delay_min", "value", "100").thresholds();
        CaseFacts f = new CaseFacts("T", EventType.DELAY, "DUB", "MAD", true, DEP, DEP, ARR, ARR.plusMinutes(100),
                null, null, null, false, null);
        assertEquals("LT_3H", bucketer.buckets(f, t, shortKm, airports).get("delay_bucket"));
        assertEquals("3H_TO_LT_4H", bucketer.buckets(f, patched, shortKm, airports).get("delay_bucket"));
    }

    private String band(String from, String to, double km) {
        CaseFacts f = new CaseFacts("T", EventType.DELAY, from, to, true, DEP, DEP, ARR, ARR, null, null, null,
                false, null);
        return bucketer.buckets(f, t, km, airports).get("band");
    }

    /** A delay that leaves at the given time, which may be written at any offset, and arrives on time. */
    private Map<String, String> leaving(String scheduled, String actual) {
        return bucketer.buckets(new CaseFacts("T", EventType.DELAY, "DUB", "MAD", true, OffsetDateTime.parse(scheduled),
                OffsetDateTime.parse(actual), ARR, ARR, null, null, null, false, null), t, shortKm, airports);
    }

    private Map<String, String> delay(OffsetDateTime scheduled, int departureLate, int arrivalLate) {
        return bucketer.buckets(new CaseFacts("T", EventType.DELAY, "DUB", "MAD", true, scheduled,
                scheduled.plusMinutes(departureLate), ARR, ARR.plusMinutes(arrivalLate), null, null, null, false,
                null), t, shortKm, airports);
    }

    /** Re-routed to leave the given minutes after the scheduled departure (negative is before it). */
    private Map<String, String> cancelled(int notice, int departureShift, int arrivalLate) {
        return bucketer.buckets(new CaseFacts("T", EventType.CANCELLATION, "DUB", "MAD", true, DEP, null, ARR,
                null, notice, DEP.plusMinutes(departureShift), ARR.plusMinutes(arrivalLate), false, null),
                t, shortKm, airports);
    }
}

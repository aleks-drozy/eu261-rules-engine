package rights.engine;

import static rights.rules.TableSchemas.*;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import rights.io.AirportTable;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Zone;
import rights.rules.Thresholds;

/**
 * The normal bucketer. Every cut point is read from the thresholds by name, and no number is written here.
 * Delays are worked out on instants, so the two times may carry different UTC offsets. A column the event type
 * has no fact for is given the value of a zero fact: no delay, 0 days of notice, no re-routing. The tables
 * accept any value there, but every column needs one (DECISIONS.md, M5.2).
 */
public final class StandardBucketer implements Bucketer {

    @Override
    public Map<String, String> buckets(CaseFacts f, Thresholds t, double km, AirportTable airports) {
        boolean delay = f.event() == EventType.DELAY;
        Zone from = airports.get(f.origin()).zone();
        Zone to = airports.get(f.destination()).zone();
        String band = band(t, km, from == Zone.EU_EEA_CH && to == Zone.EU_EEA_CH);
        long arrivalDelay = delay ? minutes(f.schedArr(), f.actualArr()) : 0;
        long departureDelay = delay ? minutes(f.schedDep(), f.actualDep()) : 0;
        int notice = delay ? 0 : Objects.requireNonNull(f.noticeDays(), "a cancellation needs noticeDays");
        boolean rerouted = !delay && f.rerouteDep() != null;
        OffsetDateTime newDeparture = delay ? f.actualDep() : f.rerouteDep();
        Map<String, String> b = new LinkedHashMap<>();
        b.put(DEPARTS_ZONE, from.name());
        b.put(ARRIVES_ZONE, to.name());
        b.put(CARRIER_IS_EU, yesNo(f.carrierIsEu()));
        b.put(EVENT, f.event().name());
        b.put(BAND, band);
        b.put(EXTRAORDINARY, yesNo(f.extraordinary()));
        b.put(DELAY_BUCKET, delayBucket(t, arrivalDelay));
        b.put(NOTICE_BUCKET, noticeBucket(t, notice));
        b.put(REROUTE_EXEMPT, yesNo(rerouted && insideWindow(f, t, notice)));
        b.put(REROUTE_REDUCTION, yesNo(rerouted && minutes(f.schedArr(), f.rerouteArr()) <= reductionMax(t, band)));
        b.put(DEP_DELAY_BUCKET, departureDelayBucket(t, departureDelay));
        b.put(REROUTED, yesNo(rerouted));
        b.put(OVERNIGHT, yesNo(newDeparture != null && laterLocalDate(newDeparture, f.schedDep())));
        b.put(DEP_DELAY_GE_5H, yesNo(departureDelay >= t.minutes("refund_delay_min")));
        return b;
    }

    /** Over the SHORT limit with both airports in the zone is MEDIUM, however far (Art 7(1)(b), I5). */
    private static String band(Thresholds t, double km, boolean bothInZone) {
        if (km <= t.km("band_short_max_km")) {
            return BAND_SHORT;
        }
        if (bothInZone || km <= t.km("band_medium_max_km")) {
            return BAND_MEDIUM;
        }
        return BAND_LONG;
    }

    private static String delayBucket(Thresholds t, long minutes) {
        if (minutes < t.minutes("comp_delay_min")) {
            return DELAY_LT_3H;
        }
        if (minutes < t.minutes("comp_delay_full_long_min")) {
            return DELAY_3H_TO_LT_4H;
        }
        return DELAY_GE_4H;
    }

    private static String noticeBucket(Thresholds t, int days) {
        if (days >= t.days("notice_full_days")) {
            return NOTICE_GE_14D;
        }
        if (days >= t.days("notice_mid_days")) {
            return NOTICE_D7_TO_13;
        }
        return NOTICE_LT_7D;
    }

    /** The cut points are the care lines of the three bands, so a bucket label is a label only (M3.1). */
    private static String departureDelayBucket(Thresholds t, long minutes) {
        if (minutes < t.minutes("care_delay_short_min")) {
            return DEP_LT_2H;
        }
        if (minutes < t.minutes("care_delay_medium_min")) {
            return DEP_2H_TO_LT_3H;
        }
        if (minutes < t.minutes("care_delay_long_min")) {
            return DEP_3H_TO_LT_4H;
        }
        return DEP_GE_4H;
    }

    /** Art 5(1)(c)(ii) and (iii). With full notice no window applies, and the notice alone decides. */
    private static boolean insideWindow(CaseFacts f, Thresholds t, int notice) {
        if (notice >= t.days("notice_full_days")) {
            return false;
        }
        boolean mid = notice >= t.days("notice_mid_days");
        long early = minutes(f.rerouteDep(), f.schedDep());
        long late = minutes(f.schedArr(), f.rerouteArr());
        return early <= t.minutes(mid ? "reroute_mid_early_max" : "reroute_short_early_max")
                && late < t.minutes(mid ? "reroute_mid_late_lt" : "reroute_short_late_lt");
    }

    private static int reductionMax(Thresholds t, String band) {
        if (band.equals(BAND_SHORT)) {
            return t.minutes("reduction_short_max");
        }
        return t.minutes(band.equals(BAND_MEDIUM) ? "reduction_medium_max" : "reduction_long_max");
    }

    /** Each time is read at its own offset, which is the local time of the airport (I7). */
    private static boolean laterLocalDate(OffsetDateTime newDeparture, OffsetDateTime scheduled) {
        return newDeparture.toLocalDate().isAfter(scheduled.toLocalDate());
    }

    /** Whole minutes from one instant to the other, negative when the second is earlier. */
    private static long minutes(OffsetDateTime from, OffsetDateTime to) {
        return Duration.between(from, to).toMinutes();
    }

    private static String yesNo(boolean value) {
        return value ? YES : NO;
    }
}

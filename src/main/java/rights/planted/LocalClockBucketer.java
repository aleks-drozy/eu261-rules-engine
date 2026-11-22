package rights.planted;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import rights.engine.Bucketer;
import rights.engine.StandardBucketer;
import rights.io.AirportTable;
import rights.model.CaseFacts;
import rights.rules.Thresholds;

/**
 * Planted bug C03, deliberately wrong. Kind: local-time arithmetic in place of instants. Every delay and every
 * re-routing gap is worked out from the local clock times with the UTC offsets dropped, the same as taking the
 * minutes between toLocalDateTime() values. When the two times carry different offsets the number of minutes is
 * wrong by the difference. The local dates, and so the overnight bucket, are as the normal bucketer has them.
 */
public final class LocalClockBucketer implements Bucketer {

    private final Bucketer normal = new StandardBucketer();

    @Override
    public Map<String, String> buckets(CaseFacts f, Thresholds t, double km, AirportTable airports) {
        CaseFacts local = new CaseFacts(f.id(), f.event(), f.origin(), f.destination(), f.carrierIsEu(),
                clock(f.schedDep()), clock(f.actualDep()), clock(f.schedArr()), clock(f.actualArr()),
                f.noticeDays(), clock(f.rerouteDep()), clock(f.rerouteArr()), f.extraordinary(),
                f.distanceKmOverride());
        return normal.buckets(local, t, km, airports);
    }

    /** The same local clock time read as if it were at UTC, so every time is in one zone. */
    private static OffsetDateTime clock(OffsetDateTime time) {
        return time == null ? null : time.withOffsetSameLocal(ZoneOffset.UTC);
    }
}

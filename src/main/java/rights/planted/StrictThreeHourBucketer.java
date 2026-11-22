package rights.planted;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import rights.engine.Bucketer;
import rights.engine.StandardBucketer;
import rights.io.AirportTable;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.rules.TableSchemas;
import rights.rules.Thresholds;

/**
 * Planted bug C01, deliberately wrong. Kind: a comparison operator at a threshold. The normal bucketer with one
 * comparison changed: an arrival delay of exactly comp_delay_min is put under the 3 hour line, as if the rule
 * said "more than 3 hours" and not "3 hours or more". Every other bucket is the normal one.
 */
public final class StrictThreeHourBucketer implements Bucketer {

    private final Bucketer normal = new StandardBucketer();

    @Override
    public Map<String, String> buckets(CaseFacts f, Thresholds t, double km, AirportTable airports) {
        Map<String, String> b = new LinkedHashMap<>(normal.buckets(f, t, km, airports));
        // The normal bucketer asks "minutes < comp_delay_min". This one asks "<=".
        if (f.event() == EventType.DELAY
                && Duration.between(f.schedArr(), f.actualArr()).toMinutes() <= t.minutes("comp_delay_min")) {
            b.put(TableSchemas.DELAY_BUCKET, TableSchemas.DELAY_LT_3H);
        }
        return b;
    }
}

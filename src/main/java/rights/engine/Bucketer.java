package rights.engine;

import java.util.Map;
import rights.io.AirportTable;
import rights.model.CaseFacts;
import rights.rules.Thresholds;

/** Turns the facts of one case into the bucket values the decision tables are asked with, in one map. */
public interface Bucketer {

    Map<String, String> buckets(CaseFacts f, Thresholds t, double km, AirportTable airports);
}

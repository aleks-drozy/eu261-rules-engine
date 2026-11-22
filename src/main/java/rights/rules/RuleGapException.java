package rights.rules;

import java.util.Map;

/** No row of a table matches the bucket values asked about. */
public final class RuleGapException extends RuntimeException {

    public RuleGapException(String table, Map<String, String> buckets) {
        super("table " + table + ": no row matches " + buckets);
    }
}

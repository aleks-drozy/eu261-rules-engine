package rights.rules;

import java.util.List;
import java.util.Map;

/** More than one row of a table matches the bucket values asked about. The message names the rows. */
public final class RuleOverlapException extends RuntimeException {

    private final List<String> rowIds;

    public RuleOverlapException(String table, Map<String, String> buckets, List<String> rowIds) {
        super("table " + table + ": rows " + String.join(", ", rowIds) + " all match " + buckets);
        this.rowIds = List.copyOf(rowIds);
    }

    public List<String> rowIds() {
        return rowIds;
    }
}

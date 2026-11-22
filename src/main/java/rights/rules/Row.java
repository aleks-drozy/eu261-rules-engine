package rights.rules;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One row of a decision table. A condition cell is one value, several values joined with a bar (A|B), or a
 * star for any value. The outcome cells, the article and the note are what the row answers with.
 */
public record Row(String id, Map<String, String> conditions, Map<String, String> outcomes, String article,
        String note) {

    /** The condition cell that accepts every value of its column. */
    public static final String ANY = "*";

    public Row {
        conditions = Collections.unmodifiableMap(new LinkedHashMap<>(conditions));
        outcomes = Collections.unmodifiableMap(new LinkedHashMap<>(outcomes));
    }

    /** The values a condition cell lists. The star is not a list and is tested for before this is called. */
    public static List<String> cellValues(String cell) {
        return Arrays.asList(cell.split("\\|", -1));
    }

    /** True when every condition cell of this row accepts the bucket value given for its column. */
    public boolean matches(Map<String, String> buckets) {
        for (Map.Entry<String, String> condition : conditions.entrySet()) {
            String cell = condition.getValue();
            String bucket = buckets.get(condition.getKey());
            if (!cell.equals(ANY) && !cellValues(cell).contains(bucket)) {
                return false;
            }
        }
        return true;
    }
}

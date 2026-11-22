package rights.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Looks at every row and requires exactly one match. There is no "first row wins": if two rows matched the
 * same facts the answer would depend on row order, so that is an error here.
 */
public final class ExactlyOneEvaluator implements TableEvaluator {

    @Override
    public Row evaluate(DecisionTable t, Map<String, String> buckets) {
        Map<String, String> asked = t.bucketsFor(buckets);
        List<Row> matching = new ArrayList<>();
        List<String> matchingIds = new ArrayList<>();
        for (Row row : t.rows()) {
            if (row.matches(asked)) {
                matching.add(row);
                matchingIds.add(row.id());
            }
        }
        if (matching.isEmpty()) {
            throw new RuleGapException(t.name(), asked);
        }
        if (matching.size() > 1) {
            throw new RuleOverlapException(t.name(), asked, matchingIds);
        }
        return matching.get(0);
    }
}

package rights.planted;

import java.util.Map;
import rights.rules.DecisionTable;
import rights.rules.Row;
import rights.rules.RuleGapException;
import rights.rules.TableEvaluator;

/**
 * Planted bug C04, deliberately wrong. Kind: an evaluator that takes the first matching row. A copy of the normal
 * evaluator that returns as soon as one row matches and does not look for a second, so an overlap between two
 * rows would be settled by row order and not reported. No match is still a gap.
 */
public final class FirstMatchEvaluator implements TableEvaluator {

    @Override
    public Row evaluate(DecisionTable t, Map<String, String> buckets) {
        Map<String, String> asked = t.bucketsFor(buckets);
        for (Row row : t.rows()) {
            if (row.matches(asked)) {
                return row;
            }
        }
        throw new RuleGapException(t.name(), asked);
    }
}

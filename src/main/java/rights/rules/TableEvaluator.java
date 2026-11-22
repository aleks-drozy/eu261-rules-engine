package rights.rules;

import java.util.Map;

/** Picks the row of a table that answers for a set of bucket values. */
public interface TableEvaluator {

    Row evaluate(DecisionTable t, Map<String, String> buckets);
}

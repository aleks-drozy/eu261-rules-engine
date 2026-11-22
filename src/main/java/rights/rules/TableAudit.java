package rights.rules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rights.rules.DecisionTable.Column;

/**
 * Checks a whole table before any case is run: every combination of allowed values is tried against every
 * row. A combination no row matches is a gap. A combination two rows match is an overlap.
 */
public final class TableAudit {

    /** One combination that two rows both match. Each further matching row is paired with the first. */
    public record Overlap(Map<String, String> combination, String firstRowId, String secondRowId) {
    }

    public record AuditResult(int combinations, List<Map<String, String>> gaps, List<Overlap> overlaps) {

        public boolean clean() {
            return gaps.isEmpty() && overlaps.isEmpty();
        }
    }

    private TableAudit() {
    }

    public static AuditResult audit(DecisionTable table) {
        List<Map<String, String>> combinations = combinations(table.columns());
        List<Map<String, String>> gaps = new ArrayList<>();
        List<Overlap> overlaps = new ArrayList<>();
        for (Map<String, String> combination : combinations) {
            List<Row> matching = new ArrayList<>();
            for (Row row : table.rows()) {
                if (row.matches(combination)) {
                    matching.add(row);
                }
            }
            if (matching.isEmpty()) {
                gaps.add(combination);
            }
            for (int other = 1; other < matching.size(); other++) {
                overlaps.add(new Overlap(combination, matching.get(0).id(), matching.get(other).id()));
            }
        }
        return new AuditResult(combinations.size(), gaps, overlaps);
    }

    /**
     * Every way to pick one allowed value per column. It starts with one empty pick and makes the list
     * longer one column at a time: each pick so far is copied once for each value of the next column.
     */
    static List<Map<String, String>> combinations(List<Column> columns) {
        List<Map<String, String>> picks = new ArrayList<>();
        picks.add(new LinkedHashMap<>());
        for (Column column : columns) {
            List<Map<String, String>> longer = new ArrayList<>();
            for (Map<String, String> pick : picks) {
                for (String value : column.allowed()) {
                    Map<String, String> next = new LinkedHashMap<>(pick);
                    next.put(column.name(), value);
                    longer.add(next);
                }
            }
            picks = longer;
        }
        return picks;
    }
}

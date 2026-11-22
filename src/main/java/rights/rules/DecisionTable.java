package rights.rules;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A decision table: its name, its condition columns with the values each may hold, and its rows. The rows
 * have no order. Which row answers a question is decided by a TableEvaluator, and whether the rows cover
 * every combination exactly once is checked by TableAudit. Neither is checked here.
 */
public record DecisionTable(String name, List<Column> columns, List<Row> rows) {

    /** A condition column and the bucket values it may hold. */
    public record Column(String name, List<String> allowed) {

        public Column {
            allowed = List.copyOf(allowed);
        }
    }

    public DecisionTable {
        columns = List.copyOf(columns);
        rows = List.copyOf(rows);
        for (Row row : rows) {
            boolean fits = row.conditions().size() == columns.size();
            for (Column column : columns) {
                fits = fits && row.conditions().containsKey(column.name());
            }
            if (!fits) {
                throw new IllegalArgumentException("table " + name + " row " + row.id()
                        + ": the condition cells " + row.conditions().keySet() + " do not fit the columns");
            }
        }
    }

    /**
     * The bucket value for each column of this table, in column order. The map given may hold buckets for
     * other tables too. A column with no value, or with a value the column does not allow, is a mistake in
     * the caller, so it is refused here and is not treated as "no row matches".
     */
    public Map<String, String> bucketsFor(Map<String, String> buckets) {
        Map<String, String> mine = new LinkedHashMap<>();
        for (Column column : columns) {
            String value = buckets.get(column.name());
            if (value == null || !column.allowed().contains(value)) {
                throw new IllegalArgumentException("table " + name + ": column '" + column.name()
                        + "' was given '" + value + "', allowed values are " + column.allowed());
            }
            mine.put(column.name(), value);
        }
        return mine;
    }
}

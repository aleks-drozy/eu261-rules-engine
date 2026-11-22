package rights.rules;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import rights.io.Csv;
import rights.io.CsvException;
import rights.io.CsvRow;
import rights.rules.DecisionTable.Column;
import rights.rules.TableSchemas.Schema;

/**
 * A rule pack: one folder with a thresholds file and four decision table files. A pack is never changed
 * after it is built. Loading checks the structure of the files only. It does not check that the rows of a
 * table cover every combination exactly once: that is what TableAudit is for.
 */
public final class RulePack {

    /** The five files of every pack: the thresholds, then one file per table in the order the engine asks them. */
    public static final List<String> FILES = Stream.concat(Stream.of(Thresholds.FILE),
            TableSchemas.all().stream().map(Schema::file)).toList();

    private final String name;
    /** Every cell as read, by file name. Kept so that a patched copy goes through the same checks. */
    private final Map<String, List<CsvRow>> cells;
    private final Thresholds thresholds;
    private final Map<String, DecisionTable> tables = new LinkedHashMap<>();

    private RulePack(String name, Map<String, List<CsvRow>> cells) {
        this.name = name;
        this.cells = cells;
        this.thresholds = Thresholds.fromRows(cells.get(Thresholds.FILE));
        for (Schema schema : TableSchemas.all()) {
            tables.put(schema.name(), buildTable(schema, cells.get(schema.file())));
        }
    }

    /** Reads the five files of the folder. A missing file or a bad row throws RulePackException. */
    public static RulePack load(Path dir) {
        try {
            Map<String, List<CsvRow>> cells = new LinkedHashMap<>();
            for (String file : FILES) {
                List<CsvRow> rows = Csv.rows(dir.resolve(file));
                if (rows.isEmpty()) {
                    throw new CsvException(Csv.shown(dir.resolve(file)), "has a header row but no other row");
                }
                cells.put(file, rows);
            }
            return new RulePack(dir.toAbsolutePath().normalize().getFileName().toString(), cells);
        } catch (CsvException e) {
            throw new RulePackException(e.getMessage(), e);
        }
    }

    /**
     * A new pack with one cell changed. This pack is left as it was. The file is a file name such as
     * care.csv, and the key is the row id, or the threshold name in the thresholds file. An unknown file,
     * key or column is refused, and so is a new value that breaks the structure checks.
     */
    public RulePack withPatch(String file, String key, String column, String value) {
        List<CsvRow> rows = cells.get(file);
        if (rows == null) {
            throw new IllegalArgumentException("unknown rule file: " + file);
        }
        if (!rows.get(0).cells().containsKey(column)) {
            throw new IllegalArgumentException("unknown column '" + column + "' in " + file);
        }
        String keyColumn = file.equals(Thresholds.FILE) ? Thresholds.NAME : TableSchemas.ROW_ID;
        List<CsvRow> patched = new ArrayList<>();
        boolean found = false;
        for (CsvRow row : rows) {
            if (row.cells().get(keyColumn).equals(key)) {
                Map<String, String> changed = new LinkedHashMap<>(row.cells());
                changed.put(column, value);
                patched.add(new CsvRow(row.file(), row.line(), Collections.unmodifiableMap(changed)));
                found = true;
            } else {
                patched.add(row);
            }
        }
        if (!found) {
            throw new IllegalArgumentException("unknown key '" + key + "' in " + file);
        }
        Map<String, List<CsvRow>> copy = new LinkedHashMap<>(cells);
        copy.put(file, patched);
        try {
            return new RulePack(name, copy);
        } catch (CsvException e) {
            throw new RulePackException(e.getMessage(), e);
        }
    }

    public Thresholds thresholds() {
        return thresholds;
    }

    /** The table with this name, for example scope. An unknown name is an error, never a null. */
    public DecisionTable table(String tableName) {
        DecisionTable table = tables.get(tableName);
        if (table == null) {
            throw new IllegalArgumentException("unknown table: " + tableName);
        }
        return table;
    }

    public List<DecisionTable> tables() {
        return new ArrayList<>(tables.values());
    }

    /** The name of the folder the pack was loaded from. */
    public String name() {
        return name;
    }

    /** The number of rows in the four decision tables together. Thresholds are not counted. */
    public int rowCount() {
        int count = 0;
        for (DecisionTable table : tables.values()) {
            count += table.rows().size();
        }
        return count;
    }

    /** Refuses a file whose header is not exactly the expected columns. Column order is free. */
    static void checkColumns(List<CsvRow> rows, List<String> expected) {
        CsvRow first = rows.get(0);
        Set<String> found = first.cells().keySet();
        if (!found.equals(new HashSet<>(expected))) {
            throw new CsvException(first.file(), 1, "columns must be " + expected + " but were " + found);
        }
    }

    private static DecisionTable buildTable(Schema schema, List<CsvRow> rows) {
        List<String> expected = new ArrayList<>(List.of(TableSchemas.ROW_ID));
        for (Column column : schema.conditions()) {
            expected.add(column.name());
        }
        for (Column column : schema.outcomes()) {
            expected.add(column.name());
        }
        expected.addAll(List.of(TableSchemas.ARTICLE, TableSchemas.NOTE));
        checkColumns(rows, expected);
        List<Row> built = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (CsvRow row : rows) {
            String id = row.text(TableSchemas.ROW_ID);
            if (!ids.add(id)) {
                throw row.error("row id " + id + " appears twice");
            }
            Map<String, String> conditions = new LinkedHashMap<>();
            for (Column column : schema.conditions()) {
                conditions.put(column.name(), conditionCell(row, id, column));
            }
            Map<String, String> outcomes = new LinkedHashMap<>();
            for (Column column : schema.outcomes()) {
                outcomes.put(column.name(), outcomeCell(row, id, column));
            }
            built.add(new Row(id, conditions, outcomes, row.text(TableSchemas.ARTICLE),
                    row.text(TableSchemas.NOTE)));
        }
        return new DecisionTable(schema.name(), schema.conditions(), built);
    }

    /** A condition cell is the star, or one allowed value, or several joined with a bar. */
    private static String conditionCell(CsvRow row, String id, Column column) {
        String cell = row.text(column.name());
        if (!cell.equals(Row.ANY) && !column.allowed().containsAll(Row.cellValues(cell))) {
            throw row.error("row " + id + ": column '" + column.name() + "' holds '" + cell
                    + "', allowed are " + column.allowed() + ", several joined with |, or * for any");
        }
        return cell;
    }

    private static String outcomeCell(CsvRow row, String id, Column column) {
        String cell = row.text(column.name());
        if (column.allowed().equals(TableSchemas.WHOLE_NUMBER)) {
            if (row.wholeNumber(column.name()) < 0) {
                throw row.error("row " + id + ": column '" + column.name() + "' must be 0 or more");
            }
        } else if (!column.allowed().contains(cell)) {
            throw row.error("row " + id + ": column '" + column.name() + "' holds '" + cell
                    + "', allowed are " + column.allowed());
        }
        return cell;
    }
}

package rights.rules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rights.io.CsvRow;

/**
 * The named numbers of a rule pack, read from its thresholds file. Each has a unit, and it can only be read
 * through the method for that unit, so minutes are never compared with days by accident.
 */
public final class Thresholds {

    public static final String FILE = "thresholds.csv";
    public static final String NAME = "name";
    public static final String MINUTES = "minutes";
    public static final String DAYS = "days";
    public static final String KM = "km";

    private static final List<String> COLUMNS = List.of(NAME, "value", "unit", "comparison", "source");
    private static final List<String> UNITS = List.of(MINUTES, DAYS, KM);

    private record Entry(int value, String unit, String comparison, String source) {
    }

    private final Map<String, Entry> byName;

    private Thresholds(Map<String, Entry> byName) {
        this.byName = byName;
    }

    /** Builds the thresholds from the rows of the file. A bad row throws CsvException with file and line. */
    static Thresholds fromRows(List<CsvRow> rows) {
        RulePack.checkColumns(rows, COLUMNS);
        Map<String, Entry> byName = new LinkedHashMap<>();
        for (CsvRow row : rows) {
            String name = row.text(NAME);
            int value = row.wholeNumber("value");
            String unit = row.text("unit");
            if (value < 0 || !UNITS.contains(unit)) {
                throw row.error("threshold " + name + " needs a value of 0 or more and a unit from " + UNITS
                        + " but has value " + value + " and unit '" + unit + "'");
            }
            Entry entry = new Entry(value, unit, row.text("comparison"), row.text("source"));
            if (byName.put(name, entry) != null) {
                throw row.error("threshold " + name + " appears twice");
            }
        }
        return new Thresholds(byName);
    }

    public int minutes(String name) {
        return value(name, MINUTES);
    }

    public int days(String name) {
        return value(name, DAYS);
    }

    public int km(String name) {
        return value(name, KM);
    }

    /** Every threshold name, in file order. */
    public List<String> names() {
        return new ArrayList<>(byName.keySet());
    }

    /** The article or ruling the threshold comes from, as written in the file. */
    public String source(String name) {
        return entry(name).source();
    }

    /** The plain words in the file that say which way the comparison goes. */
    public String comparison(String name) {
        return entry(name).comparison();
    }

    private int value(String name, String unit) {
        Entry entry = entry(name);
        if (!entry.unit().equals(unit)) {
            throw new IllegalArgumentException(
                    "threshold " + name + " is in " + entry.unit() + " and was asked for in " + unit);
        }
        return entry.value();
    }

    private Entry entry(String name) {
        Entry entry = byName.get(name);
        if (entry == null) {
            throw new IllegalArgumentException("unknown threshold: " + name);
        }
        return entry;
    }
}

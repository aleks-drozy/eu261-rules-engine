package rights.io;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Map;

/**
 * One data row with its file and line number, so that a bad cell is reported with the place to fix it.
 * Every method throws CsvException when the column is missing or the cell cannot be read as asked.
 */
public record CsvRow(String file, int line, Map<String, String> cells) {

    /** True when the cell holds some text. Optional cells are tested with this before they are read. */
    public boolean has(String column) {
        String value = cells.get(column);
        if (value == null) {
            throw error("column '" + column + "' is missing from the header");
        }
        return !value.isEmpty();
    }

    /** The text of a cell that must not be empty. */
    public String text(String column) {
        if (!has(column)) {
            throw error("column '" + column + "' is empty");
        }
        return cells.get(column);
    }

    public int wholeNumber(String column) {
        try {
            return Integer.parseInt(text(column));
        } catch (NumberFormatException e) {
            throw bad(column, "a whole number");
        }
    }

    /** A finite number. NaN is refused because every comparison with it is false, so it would pass a range check. */
    public double decimal(String column) {
        try {
            double value = Double.parseDouble(text(column));
            if (!Double.isFinite(value)) {
                throw bad(column, "a finite number");
            }
            return value;
        } catch (NumberFormatException e) {
            throw bad(column, "a number");
        }
    }

    public boolean yesNo(String column) {
        String value = text(column);
        if (!value.equals("Y") && !value.equals("N")) {
            throw bad(column, "Y or N");
        }
        return value.equals("Y");
    }

    /** A time with its UTC offset, for example 2026-03-14T09:30+01:00. Seconds are refused (docs/CASE_FORMAT.md). */
    public OffsetDateTime timestamp(String column) {
        try {
            OffsetDateTime time = OffsetDateTime.parse(text(column));
            if (time.getSecond() != 0 || time.getNano() != 0) {
                throw bad(column, "a time in whole minutes, with no seconds");
            }
            return time;
        } catch (DateTimeParseException e) {
            throw bad(column, "a time with an offset such as 2026-03-14T09:30+01:00");
        }
    }

    /** One of the allowed enum values, spelled exactly. Call it with the enum's values(). */
    public <E extends Enum<E>> E choice(String column, E[] allowed) {
        String value = text(column);
        for (E option : allowed) {
            if (option.name().equals(value)) {
                return option;
            }
        }
        throw bad(column, "one of " + Arrays.toString(allowed));
    }

    /** An exception for this row, for problems the caller finds itself. */
    public CsvException error(String problem) {
        return new CsvException(file, line, problem);
    }

    private CsvException bad(String column, String wanted) {
        return error("column '" + column + "' must be " + wanted + " but was '" + cells.get(column) + "'");
    }
}

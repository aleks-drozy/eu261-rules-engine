package rights.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads a small CSV file and fails loudly. The first line is the header and gives the keys of every row.
 *
 * <p>A field may be wrapped in double quotes so that it can hold a comma, and a quote inside a quoted field is
 * written twice. A field cannot run over two lines, so the line number of a row is always its line in the file.
 * Nothing is trimmed and no line is skipped: a blank line is a ragged row.
 */
public final class Csv {

    /** Some editors put this invisible character at the start of a file. It would end up inside a column name. */
    private static final char BYTE_ORDER_MARK = 0xFEFF;

    private Csv() {
    }

    /** Every data row as a map from column name to cell text, in file order. */
    public static List<Map<String, String>> read(Path file) {
        String shown = shown(file);
        List<String> lines = readLines(file, shown);
        if (lines.isEmpty()) {
            throw new CsvException(shown, "the file is empty, a header row is needed");
        }
        if (lines.get(0).indexOf(BYTE_ORDER_MARK) == 0) {
            throw new CsvException(shown, 1, "starts with a byte order mark, save it as UTF-8 without one");
        }
        List<String> header = splitLine(lines.get(0), shown, 1);
        if (new HashSet<>(header).size() != header.size() || header.contains("")) {
            throw new CsvException(shown, 1, "column names must be unique and not empty");
        }
        List<Map<String, String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            int line = i + 1;
            List<String> fields = splitLine(lines.get(i), shown, line);
            if (fields.size() != header.size()) {
                throw new CsvException(shown, line,
                        "expected " + header.size() + " fields but found " + fields.size());
            }
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < header.size(); c++) {
                row.put(header.get(c), fields.get(c));
            }
            rows.add(Collections.unmodifiableMap(row));
        }
        return rows;
    }

    /** The same rows as read, each wrapped with its file and line number for error messages. */
    public static List<CsvRow> rows(Path file) {
        List<CsvRow> rows = new ArrayList<>();
        for (Map<String, String> cells : read(file)) {
            // The header is line 1, so the first data row is line 2.
            rows.add(new CsvRow(shown(file), rows.size() + 2, cells));
        }
        return rows;
    }

    /** The path as it is printed: forward slashes on every operating system. */
    public static String shown(Path file) {
        return file.toString().replace('\\', '/');
    }

    private static List<String> readLines(Path file, String shown) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new CsvException(shown, "file not found");
        } catch (IOException e) {
            throw new CsvException(shown, "cannot be read as UTF-8 text (" + e.getClass().getSimpleName() + ")");
        }
    }

    private static List<String> splitLine(String text, String shown, int line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean justClosed = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            boolean quoteTwice = ch == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"';
            if (inQuotes && quoteTwice) {
                field.append('"');
                i++;
            } else if (inQuotes && ch == '"') {
                inQuotes = false;
                justClosed = true;
            } else if (inQuotes) {
                field.append(ch);
            } else if (ch == ',') {
                fields.add(field.toString());
                field.setLength(0);
                justClosed = false;
            } else if (justClosed) {
                throw new CsvException(shown, line, "text after a closing quote");
            } else if (ch == '"' && field.length() == 0) {
                inQuotes = true;
            } else if (ch == '"') {
                throw new CsvException(shown, line, "quote in the middle of an unquoted field");
            } else {
                field.append(ch);
            }
        }
        if (inQuotes) {
            throw new CsvException(shown, line, "a quoted field is not closed");
        }
        fields.add(field.toString());
        return fields;
    }
}

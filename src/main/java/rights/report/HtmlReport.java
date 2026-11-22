package rights.report;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.Csv;
import rights.io.DataPaths;

/**
 * The report page: one static UTF-8 file with no scripts. It holds the status statement, the rule pack files
 * as tables, the worked cases and the planted-bug section. Plain on purpose: styling was cut at the size
 * checkpoint (DECISIONS.md G2).
 */
public final class HtmlReport {

    /** The files of the rule pack, in the order the page shows them. */
    static final List<String> PACK_FILES =
            List.of("thresholds.csv", "scope.csv", "compensation.csv", "care.csv", "refund.csv");

    private HtmlReport() {
    }

    /** Writes the page from the repo in the current directory. The cases are decided by the shipped engine. */
    public static void write(Path page) {
        StringBuilder html = new StringBuilder("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n");
        html.append("<meta charset=\"utf-8\">\n<title>EU261 Rules Engine report</title>\n");
        html.append("<style>td, th { border: 1px solid gray; padding: 2px 6px; }</style>\n</head>\n<body>\n");
        html.append("<h1>EU261 Rules Engine report</h1>\n");
        try {
            paragraph(html, Files.readAllLines(Path.of(DataPaths.RULE_PACK_NOTES), StandardCharsets.UTF_8).get(0));
            paragraph(html, "Not legal advice. Not a claims tool.");
            for (String file : PACK_FILES) {
                html.append("<h2>").append(DataPaths.RULE_PACK).append('/').append(file).append("</h2>\n");
                List<Map<String, String>> rows = Csv.read(Path.of(DataPaths.RULE_PACK, file));
                List<List<String>> cells = rows.stream().map(row -> List.copyOf(row.values())).toList();
                table(html, List.copyOf(rows.get(0).keySet()), cells);
            }
            html.append("<h2>Worked cases, as the engine decides them</h2>\n");
            Engine engine = EngineFactory.standard(Path.of(""));
            table(html, SampleOutput.HEADER, SampleOutput.rows(engine, CaseFile.load(Path.of(DataPaths.CASES))));
            html.append("<h2>Planted bugs</h2>\n");
            PlantedSection.lines(Path.of("")).forEach(line -> paragraph(html, line));
            html.append("</body>\n</html>\n");
            Files.createDirectories(page.toAbsolutePath().getParent());
            Files.writeString(page, html, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write the report " + Csv.shown(page), e);
        }
    }

    /** The first row is the header. Every cell is escaped, so text from the data cannot become markup. */
    private static void table(StringBuilder html, List<String> header, List<List<String>> rows) {
        List<List<String>> all = new ArrayList<>(List.of(header));
        all.addAll(rows);
        html.append("<table>\n");
        for (int r = 0; r < all.size(); r++) {
            String tag = r == 0 ? "th" : "td";
            html.append("<tr>");
            for (String cell : all.get(r)) {
                html.append('<').append(tag).append('>').append(escaped(cell)).append("</").append(tag).append('>');
            }
            html.append("</tr>\n");
        }
        html.append("</table>\n");
    }

    private static void paragraph(StringBuilder html, String text) {
        html.append("<p>").append(escaped(text)).append("</p>\n");
    }

    private static String escaped(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

package rights.io;

import java.util.List;

/**
 * Every data file or folder the code opens, as a path relative to the repo root, written with forward slashes
 * and in the exact letter case of the file on disk. A module that opens a new data file adds its constant here
 * and to all(), so one test can compare each spelling with the real file name.
 */
public final class DataPaths {

    public static final String AIRPORTS = "airports/airports.csv";
    public static final String CASES = "cases/cases.csv";
    /** The folder of the shipped rule pack. Its five file names are fixed by the rule pack loader. */
    public static final String RULE_PACK = "rules/eu261-2004";

    private DataPaths() {
    }

    public static List<String> all() {
        return List.of(AIRPORTS, CASES, RULE_PACK);
    }
}

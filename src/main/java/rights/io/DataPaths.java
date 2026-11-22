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
    /** The notes of the shipped pack. Its first line is the status statement. */
    public static final String RULE_PACK_NOTES = "rules/eu261-2004/PACK.md";
    /** Read by the README tests only. */
    public static final String README = "README.md";
    /** The register of planted bugs, one row per bug. Read by the counts command. */
    public static final String PLANTED_REGISTER = "planted/REGISTER.csv";
    /** Not in all(): the page is written by the demo and the report command, and is not in git. */
    public static final String REPORT = "report/index.html";

    private DataPaths() {
    }

    public static List<String> all() {
        return List.of(AIRPORTS, CASES, RULE_PACK, RULE_PACK_NOTES, README, PLANTED_REGISTER);
    }
}

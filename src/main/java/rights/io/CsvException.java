package rights.io;

/** A data file that cannot be used. The message names the file, with forward slashes, and the line if known. */
public final class CsvException extends RuntimeException {

    public CsvException(String file, String problem) {
        super(file + ": " + problem);
    }

    public CsvException(String file, int line, String problem) {
        super(file + " line " + line + ": " + problem);
    }
}

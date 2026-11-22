package rights.rules;

/** A rule pack folder that cannot be used. The message names the file and, when known, the line of the row. */
public final class RulePackException extends RuntimeException {

    public RulePackException(String message, Throwable cause) {
        super(message, cause);
    }
}

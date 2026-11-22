package rights.checks;

/** The result of one check against one engine, with a message that says what was tried and what came back. */
public record CheckResult(Status status, String message) {

    public static CheckResult pass(String message) {
        return new CheckResult(Status.PASS, message);
    }

    public static CheckResult fail(String message) {
        return new CheckResult(Status.FAIL, message);
    }
}

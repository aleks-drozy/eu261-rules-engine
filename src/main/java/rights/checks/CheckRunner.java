package rights.checks;

import rights.engine.Engine;

/** Runs a check so that a wrong answer and a crash are told apart. Everything that runs checks goes through here. */
public final class CheckRunner {

    private CheckRunner() {
    }

    /** The check's own result, which is FAIL for a wrong answer. An exception becomes ERROR, never FAIL. */
    public static CheckResult run(Check check, Engine engine) {
        try {
            CheckResult result = check.body().apply(engine);
            if (result == null) {
                return new CheckResult(Status.ERROR, check.id() + " returned no result");
            }
            return result;
        } catch (RuntimeException e) {
            return error("", e);
        }
    }

    /** The ERROR result for an exception: what was being tried, then the exception class and its message. */
    static CheckResult error(String where, RuntimeException e) {
        return new CheckResult(Status.ERROR, where + e.getClass().getSimpleName() + ": " + e.getMessage());
    }
}

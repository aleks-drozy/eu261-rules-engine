package rights.checks;

import java.util.List;
import java.util.function.Function;
import rights.engine.Engine;

/**
 * One check, written once and run by the demo, by JUnit and by the scoreboard through CheckRunner. The body
 * uses only the engine it is given, so a deliberately broken engine is tested as a whole.
 *
 * <p>The requirement is one or more ids joined with a semicolon. Each id is thresholds/name, table/row_id or
 * general/slug, for example thresholds/comp_delay_min or compensation/CP03.
 */
public record Check(String id, Technique technique, String requirement, Function<Engine, CheckResult> body) {

    /** The requirement ids, split at the semicolons. */
    public List<String> requirementIds() {
        return List.of(requirement.split(";"));
    }
}

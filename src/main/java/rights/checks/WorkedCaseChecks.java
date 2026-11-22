package rights.checks;

import java.util.ArrayList;
import java.util.List;
import rights.io.CaseFile.CaseRow;

/** One check per worked case: the engine's answer must equal the answer the case author wrote. */
final class WorkedCaseChecks {

    static final String REQUIREMENT = "general/worked-cases";

    private WorkedCaseChecks() {
    }

    static List<Check> all(List<CaseRow> cases) {
        List<Check> checks = new ArrayList<>();
        for (CaseRow row : cases) {
            String what = row.facts().id() + " " + row.facts().origin() + "-" + row.facts().destination();
            checks.add(new Check("WC-" + row.facts().id(), Technique.WORKED_CASE, REQUIREMENT,
                    engine -> Flights.compare(engine, what, row.facts(), row.expected())));
        }
        return checks;
    }
}

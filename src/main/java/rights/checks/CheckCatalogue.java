package rights.checks;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import rights.io.CaseFile;
import rights.io.DataPaths;
import rights.rules.RulePack;

/** Every check, in a fixed order: worked cases, then boundary, property, table and time checks. */
public final class CheckCatalogue {

    private CheckCatalogue() {
    }

    /** Reads the worked cases, and the shipped pack for the row ids the table checks cover. */
    public static List<Check> all(Path repoRoot) {
        List<Check> checks = new ArrayList<>();
        checks.addAll(WorkedCaseChecks.all(CaseFile.load(repoRoot.resolve(DataPaths.CASES))));
        checks.addAll(BoundaryChecks.all());
        checks.addAll(PropertyChecks.all());
        checks.addAll(TableChecks.all(RulePack.load(repoRoot.resolve(DataPaths.RULE_PACK))));
        checks.addAll(TimeChecks.all());
        Set<String> ids = new HashSet<>();
        for (Check check : checks) {
            if (!ids.add(check.id())) {
                throw new IllegalStateException("check id appears twice: " + check.id());
            }
        }
        return List.copyOf(checks);
    }
}

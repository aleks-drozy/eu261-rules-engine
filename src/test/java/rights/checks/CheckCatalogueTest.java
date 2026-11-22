package rights.checks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.io.CaseFile;
import rights.io.DataPaths;
import rights.rules.DecisionTable;
import rights.rules.Row;
import rights.rules.RulePack;

class CheckCatalogueTest {

    private static final Path ROOT = Path.of("");
    private static final List<Check> CHECKS = CheckCatalogue.all(ROOT);
    private static final Map<Technique, String> ID_PATTERNS = Map.of(Technique.WORKED_CASE, "WC-C\\d{3}",
            Technique.BOUNDARY, "BV-\\d{2}", Technique.PROPERTY, "PR-\\d{2}",
            Technique.TABLE, "TB-(scope|compensation|care|refund)", Technique.TIME, "TM-\\d{2}");

    private final RulePack pack = RulePack.load(ROOT.resolve(DataPaths.RULE_PACK));

    /** One test per check, named by its id, so a report shows exactly which check did not pass. */
    @TestFactory
    Stream<DynamicTest> everyCheckPassesAgainstTheStandardEngine() {
        Engine engine = EngineFactory.standard(ROOT);
        return CHECKS.stream().map(check -> DynamicTest.dynamicTest(check.id(), () -> {
            CheckResult result = CheckRunner.run(check, engine);
            assertEquals(Status.PASS, result.status(), check.id() + ": " + result.message());
        }));
    }

    @Test
    void idsAreUniqueFollowTheSchemeAndComeInTheSameOrderEveryTime() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < CHECKS.size(); i++) {
            Check check = CHECKS.get(i);
            assertTrue(ids.add(check.id()), "repeated id " + check.id());
            assertTrue(check.id().matches(ID_PATTERNS.get(check.technique())), check.id());
            if (i > 0) {
                assertTrue(CHECKS.get(i - 1).technique().compareTo(check.technique()) <= 0, check.id());
            }
        }
        List<Check> again = CheckCatalogue.all(ROOT);
        assertEquals(CHECKS.stream().map(Check::id).toList(), again.stream().map(Check::id).toList());
    }

    @Test
    void eachTechniqueHasAtLeastItsMinimum() {
        int cases = CaseFile.load(ROOT.resolve(DataPaths.CASES)).size();
        assertTrue(cases >= 60, cases + " worked cases");
        assertEquals(cases, count(Technique.WORKED_CASE));
        assertTrue(count(Technique.BOUNDARY) >= 34, count(Technique.BOUNDARY) + " boundary checks");
        assertTrue(count(Technique.PROPERTY) >= 8, count(Technique.PROPERTY) + " property checks");
        assertEquals(4, count(Technique.TABLE));
        assertTrue(count(Technique.TIME) >= 6, count(Technique.TIME) + " time checks");
        assertEquals(2000, PropertyChecks.TRIALS);
    }

    @Test
    void everyThresholdIsNamedByAtLeastTwoBoundaryChecks() {
        for (String name : pack.thresholds().names()) {
            int naming = 0;
            for (Check check : CHECKS) {
                if (check.technique() == Technique.BOUNDARY && check.requirementIds().contains("thresholds/" + name)) {
                    naming++;
                }
            }
            assertTrue(naming >= 2, name + " is named by " + naming + " boundary checks");
        }
    }

    @Test
    void everyRequirementIdIsARealThresholdARealTableRowOrAGeneralSlug() {
        Set<String> known = new HashSet<>();
        for (String name : pack.thresholds().names()) {
            known.add("thresholds/" + name);
        }
        for (DecisionTable table : pack.tables()) {
            for (Row row : table.rows()) {
                known.add(table.name() + "/" + row.id());
            }
        }
        for (Check check : CHECKS) {
            for (String id : check.requirementIds()) {
                assertTrue(known.contains(id) || id.matches("general/[a-z0-9-]+"), check.id() + " names " + id);
            }
        }
    }

    private static long count(Technique technique) {
        return CHECKS.stream().filter(check -> check.technique() == technique).count();
    }
}

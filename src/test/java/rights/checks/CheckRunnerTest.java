package rights.checks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import rights.engine.DistanceCalculator;
import rights.engine.Engine;
import rights.engine.GreatCircle;
import rights.engine.StandardBucketer;
import rights.io.AirportTable;
import rights.io.DataPaths;
import rights.rules.ExactlyOneEvaluator;
import rights.rules.RulePack;
import rights.rules.TableEvaluator;

class CheckRunnerTest {

    private static final Path ROOT = Path.of("");

    private final List<Check> checks = CheckCatalogue.all(ROOT);
    private final RulePack pack = RulePack.load(ROOT.resolve(DataPaths.RULE_PACK));
    private final AirportTable airports = AirportTable.load(ROOT.resolve(DataPaths.AIRPORTS));

    @Test
    void aWrongAnswerIsFailAndAThrowingEnginePartIsErrorWithItsClassAndMessage() {
        // Hand-made parts: an evaluator that always takes the first row, and a distance that throws.
        TableEvaluator firstRow = (table, buckets) -> table.rows().get(0);
        DistanceCalculator broken = (a, b) -> {
            throw new IllegalStateException("no distance for " + a.code());
        };
        Engine wrong = new Engine(pack, airports, new GreatCircle(), new StandardBucketer(), firstRow);
        Engine throwing = new Engine(pack, airports, broken, new StandardBucketer(), new ExactlyOneEvaluator());

        CheckResult failed = CheckRunner.run(check("WC-C001"), wrong);
        assertEquals(Status.FAIL, failed.status());
        assertTrue(failed.message().contains("expected in scope Y, EUR 250"), failed.message());
        CheckResult error = CheckRunner.run(check("WC-C001"), throwing);
        assertEquals(Status.ERROR, error.status());
        assertEquals("IllegalStateException: no distance for DUB", error.message());
        // A boundary check injects its distance, so the broken distance part is never asked.
        assertEquals(Status.PASS, CheckRunner.run(check("BV-01"), throwing).status());
    }

    @Test
    void aBodyThatThrowsOrReturnsNothingIsErrorAndAFailStaysFail() {
        Engine engine = engineOver(pack);
        Check throwing = new Check("X-1", Technique.TIME, "general/test", e -> {
            throw new ArithmeticException("divide by zero");
        });
        Check silent = new Check("X-2", Technique.TIME, "general/test", e -> null);
        Check failing = new Check("X-3", Technique.TIME, "general/test", e -> CheckResult.fail("wrong"));
        assertEquals(new CheckResult(Status.ERROR, "ArithmeticException: divide by zero"),
                CheckRunner.run(throwing, engine));
        assertEquals(new CheckResult(Status.ERROR, "X-2 returned no result"), CheckRunner.run(silent, engine));
        assertEquals(CheckResult.fail("wrong"), CheckRunner.run(failing, engine));
    }

    @Test
    void propertyAndTableChecksTestThePackOfTheEngineTheyAreGiven() {
        RulePack wrongAmount = pack.withPatch("compensation.csv", "CP03", "amount_eur", "260");
        RulePack overlapping = pack.withPatch("refund.csv", "RF1", "dep_delay_ge_5h", "*");
        CheckResult property = CheckRunner.run(check("PR-05"), engineOver(wrongAmount));
        assertEquals(Status.FAIL, property.status());
        assertTrue(property.message().contains("seed " + (PropertyChecks.SEED + 5) + ", case "), property.message());
        assertTrue(property.message().contains("EUR 260 is not an allowed amount, for CaseFacts["), property.message());
        CheckResult table = CheckRunner.run(check("TB-refund"), engineOver(overlapping));
        assertEquals(Status.FAIL, table.status());
        assertTrue(table.message().contains("rows RF1 and RF2 both match"), table.message());
        assertEquals(Status.PASS, CheckRunner.run(check("TB-refund"), engineOver(wrongAmount)).status());
    }

    private Engine engineOver(RulePack other) {
        return new Engine(other, airports, new GreatCircle(), new StandardBucketer(), new ExactlyOneEvaluator());
    }

    private Check check(String id) {
        return checks.stream().filter(c -> c.id().equals(id)).findFirst().orElseThrow();
    }
}

package rights.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rights.rules.TableAuditTest.row;
import static rights.rules.TableAuditTest.toy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Uses the made-up sizes and colours table of TableAuditTest. The combination L with BLUE has no row. */
class ExactlyOneEvaluatorTest {

    private final TableEvaluator evaluator = new ExactlyOneEvaluator();
    private final DecisionTable table =
            toy(row("SMALL", "S", "*"), row("BIG_RED", "M|L", "RED"), row("MEDIUM_BLUE", "M", "BLUE"));

    @Test
    void theOneMatchingRowIsReturnedWithItsOutcome() {
        Row row = evaluator.evaluate(table, Map.of("size", "M", "colour", "BLUE"));
        assertEquals("MEDIUM_BLUE", row.id());
        assertEquals("answer of MEDIUM_BLUE", row.outcomes().get("answer"));
        assertEquals("Toy article", row.article());
    }

    @Test
    void aStarCellAndAMultiValueCellMatchEachOfTheirValues() {
        assertEquals("SMALL", evaluator.evaluate(table, Map.of("size", "S", "colour", "RED")).id());
        assertEquals("SMALL", evaluator.evaluate(table, Map.of("size", "S", "colour", "BLUE")).id());
        assertEquals("BIG_RED", evaluator.evaluate(table, Map.of("size", "M", "colour", "RED")).id());
        Map<String, String> withABucketOfAnotherTable = Map.of("size", "L", "colour", "RED", "weight", "HEAVY");
        assertEquals("BIG_RED", evaluator.evaluate(table, withABucketOfAnotherTable).id());
    }

    @Test
    void noMatchingRowIsAGapThatNamesTheTableAndTheCombination() {
        RuleGapException e = assertThrows(RuleGapException.class,
                () -> evaluator.evaluate(table, Map.of("size", "L", "colour", "BLUE")));
        assertEquals("table toy: no row matches {size=L, colour=BLUE}", e.getMessage());
    }

    @Test
    void twoMatchingRowsAreAnOverlapThatNamesBothWhateverTheRowOrder() {
        DecisionTable overlapping = toy(row("SMALL_RED", "S", "RED"), row("SMALL", "S", "*"));
        RuleOverlapException e = assertThrows(RuleOverlapException.class,
                () -> evaluator.evaluate(overlapping, Map.of("size", "S", "colour", "RED")));
        assertEquals(List.of("SMALL_RED", "SMALL"), e.rowIds());
        assertEquals("table toy: rows SMALL_RED, SMALL all match {size=S, colour=RED}", e.getMessage());
        assertEquals("SMALL", evaluator.evaluate(overlapping, Map.of("size", "S", "colour", "BLUE")).id());
    }

    @Test
    void aMissingBucketOrAValueTheColumnDoesNotAllowIsRefused() {
        IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(table, Map.of("size", "S")));
        assertTrue(missing.getMessage().contains("column 'colour' was given 'null'"), missing.getMessage());
        IllegalArgumentException unknown = assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(table, Map.of("size", "XL", "colour", "RED")));
        assertTrue(unknown.getMessage().contains("column 'size' was given 'XL'"), unknown.getMessage());
    }
}

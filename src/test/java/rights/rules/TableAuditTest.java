package rights.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import rights.rules.DecisionTable.Column;
import rights.rules.TableAudit.AuditResult;
import rights.rules.TableAudit.Overlap;

/** The audit is tried on a made-up table of sizes and colours, so no rule content is needed to test it. */
class TableAuditTest {

    static final List<Column> COLUMNS = List.of(new Column("size", List.of("S", "M", "L")),
            new Column("colour", List.of("RED", "BLUE")));

    private static final Row SMALL = row("SMALL", "S", "*");
    private static final Row BIG_RED = row("BIG_RED", "M|L", "RED");
    private static final Row MEDIUM_BLUE = row("MEDIUM_BLUE", "M", "BLUE");
    private static final Row LARGE_BLUE = row("LARGE_BLUE", "L", "BLUE");
    /** MEDIUM_BLUE with its colour cell changed to a star, so it now also matches what BIG_RED matches. */
    private static final Row MEDIUM_ANY = row("MEDIUM_ANY", "M", "*");

    private static final Map<String, String> LARGE_AND_BLUE = Map.of("size", "L", "colour", "BLUE");
    private static final Map<String, String> MEDIUM_AND_RED = Map.of("size", "M", "colour", "RED");

    static Row row(String id, String size, String colour) {
        return new Row(id, Map.of("size", size, "colour", colour), Map.of("answer", "answer of " + id),
                "Toy article", "toy note");
    }

    static DecisionTable toy(Row... rows) {
        return new DecisionTable("toy", COLUMNS, List.of(rows));
    }

    @Test
    void aCleanTableHasNoGapsAndNoOverlaps() {
        AuditResult result = TableAudit.audit(toy(SMALL, BIG_RED, MEDIUM_BLUE, LARGE_BLUE));
        assertEquals(6, result.combinations());
        assertEquals(List.of(), result.gaps());
        assertEquals(List.of(), result.overlaps());
        assertTrue(result.clean());
    }

    @Test
    void aDeletedRowIsReportedAsTheUncoveredCombination() {
        AuditResult result = TableAudit.audit(toy(SMALL, BIG_RED, MEDIUM_BLUE));
        assertEquals(List.of(LARGE_AND_BLUE), result.gaps());
        assertEquals(List.of(), result.overlaps());
        assertFalse(result.clean());
    }

    @Test
    void aRowChangedToOverlapAnotherIsReportedWithBothRowIds() {
        AuditResult result = TableAudit.audit(toy(SMALL, BIG_RED, MEDIUM_ANY, LARGE_BLUE));
        assertEquals(List.of(new Overlap(MEDIUM_AND_RED, "BIG_RED", "MEDIUM_ANY")), result.overlaps());
        assertEquals(List.of(), result.gaps());
        assertFalse(result.clean());
    }

    @Test
    void aGapAndAnOverlapInOneTableAreReportedSeparately() {
        AuditResult result = TableAudit.audit(toy(SMALL, BIG_RED, MEDIUM_ANY));
        assertEquals(6, result.combinations());
        assertEquals(List.of(LARGE_AND_BLUE), result.gaps());
        assertEquals(List.of(new Overlap(MEDIUM_AND_RED, "BIG_RED", "MEDIUM_ANY")), result.overlaps());
    }

    @Test
    void aThirdRowOnTheSameCombinationIsPairedWithTheFirstAndAnEmptyTableIsAllGaps() {
        AuditResult crowded = TableAudit.audit(toy(SMALL, BIG_RED, MEDIUM_ANY, LARGE_BLUE, row("ANY_RED", "*", "RED")));
        assertEquals(new Overlap(MEDIUM_AND_RED, "BIG_RED", "MEDIUM_ANY"), crowded.overlaps().get(1));
        assertEquals(new Overlap(MEDIUM_AND_RED, "BIG_RED", "ANY_RED"), crowded.overlaps().get(2));
        assertEquals(4, crowded.overlaps().size());
        assertEquals(6, TableAudit.audit(toy()).gaps().size());
    }
}

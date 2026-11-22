package rights.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import rights.io.DataPaths;
import rights.model.Care;
import rights.model.Refund;
import rights.rules.TableAudit.AuditResult;

/** Checks the shipped rule pack itself: its files, its tables and the values its rows may answer with. */
class RealPackTest {

    /** The only amounts a row may pay, in euro. Written here so a changed amount in the file is noticed. */
    private static final Set<String> ALLOWED_AMOUNTS = Set.of("0", "125", "200", "250", "300", "400", "600");

    private final RulePack pack = RulePack.load(Path.of(DataPaths.RULE_PACK));

    @Test
    void theFolderHoldsTheFiveRuleFilesAndThePackNoteSpelledExactly() throws IOException {
        Set<String> names = new TreeSet<>();
        try (Stream<Path> files = Files.list(Path.of(DataPaths.RULE_PACK))) {
            files.forEach(file -> names.add(file.getFileName().toString()));
        }
        assertEquals(Set.of("PACK.md", "care.csv", "compensation.csv", "refund.csv", "scope.csv",
                "thresholds.csv"), names);
    }

    @Test
    void everyTableCoversEveryCombinationExactlyOnce() {
        assertEquals(List.of("scope", "compensation", "care", "refund"),
                pack.tables().stream().map(DecisionTable::name).toList());
        for (DecisionTable table : pack.tables()) {
            AuditResult result = TableAudit.audit(table);
            assertTrue(result.combinations() > 0, table.name());
            assertEquals(List.of(), result.gaps(), "gaps in " + table.name());
            assertEquals(List.of(), result.overlaps(), "overlaps in " + table.name());
        }
    }

    @Test
    void everyRowHasAnArticleAndEveryThresholdHasASource() {
        for (DecisionTable table : pack.tables()) {
            for (Row row : table.rows()) {
                assertTrue(row.article().contains("Art ") || row.article().contains("para "),
                        table.name() + " row " + row.id() + " names no article or paragraph: " + row.article());
                assertFalse(row.note().isBlank(), table.name() + " row " + row.id());
            }
        }
        assertFalse(pack.thresholds().names().isEmpty());
        for (String name : pack.thresholds().names()) {
            String source = pack.thresholds().source(name);
            assertTrue(source.contains("Art ") || source.contains("para "), name + " has source: " + source);
            assertFalse(pack.thresholds().comparison(name).isBlank(), name);
        }
    }

    @Test
    void outcomeCellsHoldOnlyAllowedValues() {
        Set<String> amountsUsed = new TreeSet<>();
        for (Row row : pack.table("compensation").rows()) {
            amountsUsed.add(row.outcomes().get(TableSchemas.AMOUNT_EUR));
        }
        assertEquals(new TreeSet<>(ALLOWED_AMOUNTS), amountsUsed);
        for (Row row : pack.table("scope").rows()) {
            assertTrue(TableSchemas.YES_NO.contains(row.outcomes().get(TableSchemas.IN_SCOPE)), row.id());
        }
        // valueOf throws for a word that is not one of the enum values, which fails the test.
        for (Row row : pack.table("care").rows()) {
            Care.valueOf(row.outcomes().get(TableSchemas.CARE));
        }
        for (Row row : pack.table("refund").rows()) {
            Refund.valueOf(row.outcomes().get(TableSchemas.REFUND));
        }
    }
}

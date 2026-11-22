package rights.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Loads toy packs written to a temp folder. The files have the real column names, because the loader checks
 * them, but every row, threshold, amount and article in them is made up.
 */
class RulePackTest {

    private static final String THRESHOLDS = "name,value,unit,comparison,source";
    private static final String SCOPE = "row_id,departs_zone,arrives_zone,carrier_is_eu,in_scope,article,note";
    private static final String COMPENSATION = "row_id,event,band,extraordinary,delay_bucket,notice_bucket,"
            + "reroute_exempt,reroute_reduction,amount_eur,article,note";
    private static final String CARE = "row_id,event,band,dep_delay_bucket,rerouted,overnight,care,article,note";
    private static final String REFUND = "row_id,event,dep_delay_ge_5h,refund,article,note";

    @TempDir
    Path temp;

    private final Map<String, List<String>> files = new LinkedHashMap<>();

    @BeforeEach
    void startFromAToyPackThatLoads() {
        files.put("thresholds.csv", List.of(THRESHOLDS, "toy_wait_min,45,minutes,wait at or above,Toy rule 1",
                "toy_notice_days,3,days,notice at or above,Toy rule 2"));
        files.put("scope.csv", List.of(SCOPE, "S1,EU_EEA_CH,*,*,Y,Toy 1,toy row", "S2,OTHER,*,Y|N,N,Toy 2,toy row"));
        files.put("compensation.csv", List.of(COMPENSATION, "P1,*,*,*,*,*,*,*,7,Toy 3,toy row"));
        files.put("care.csv", List.of(CARE, "K1,*,*,*,*,*,NONE,Toy 4,toy row"));
        files.put("refund.csv", List.of(REFUND, "F1,DELAY,*,NONE,Toy 5,toy row",
                "F2,CANCELLATION,*,REFUND,\"Toy 6, part 2\",toy row"));
    }

    @Test
    void aPackLoadsFromAFolderWithItsThresholdsAndFourTables() {
        RulePack pack = RulePack.load(write());
        assertEquals("toy-pack", pack.name());
        assertEquals(6, pack.rowCount());
        assertEquals(45, pack.thresholds().minutes("toy_wait_min"));
        assertEquals(List.of("scope", "compensation", "care", "refund"),
                pack.tables().stream().map(DecisionTable::name).toList());
        Row second = pack.table("scope").rows().get(1);
        assertEquals("S2", second.id());
        assertEquals(Map.of("departs_zone", "OTHER", "arrives_zone", "*", "carrier_is_eu", "Y|N"), second.conditions());
        assertEquals(Map.of("in_scope", "N"), second.outcomes());
        assertEquals("Toy 2", second.article());
        assertEquals("Toy 6, part 2", pack.table("refund").rows().get(1).article());
        assertThrows(IllegalArgumentException.class, () -> pack.table("luggage"));
    }

    @Test
    void aMissingFileIsRefusedByName() {
        files.remove("care.csv");
        assertTrue(loadError().endsWith("toy-pack/care.csv: file not found"));
    }

    @Test
    void anUnknownColumnIsRefused() {
        String error = errorWith("refund.csv", REFUND + ",mood", "F1,DELAY,*,NONE,Toy 5,toy row,glad");
        assertTrue(error.contains("refund.csv line 1: columns must be [row_id, event, dep_delay_ge_5h, refund,"));
        assertTrue(error.endsWith("mood]"), error);
    }

    @Test
    void aValueOutsideTheSchemaIsRefusedWithTheFileAndTheRow() {
        String condition = errorWith("care.csv", CARE, "K1,DELAY,*,*,*,*,NONE,Toy 4,toy row",
                "K2,CANCELLATION,SHORT|HUGE,*,*,*,NONE,Toy 4,toy row");
        assertTrue(condition.contains("care.csv line 3: row K2: column 'band' holds 'SHORT|HUGE'"), condition);
        String outcome = errorWith("refund.csv", REFUND, "F1,*,*,VOUCHER,Toy 5,toy row");
        assertTrue(outcome.contains("refund.csv line 2: row F1: column 'refund' holds 'VOUCHER'"), outcome);
        String amount = errorWith("compensation.csv", COMPENSATION, "P1,*,*,*,*,*,*,*,lots,Toy 3,toy row");
        assertTrue(amount.contains("compensation.csv line 2: column 'amount_eur' must be a whole number"), amount);
    }

    @Test
    void aRowWithoutAnArticleANoteOrAnIdAndAThresholdWithoutASourceAreRefused() {
        assertTrue(errorWith("scope.csv", SCOPE, "S1,*,*,*,Y,,toy row").endsWith("line 2: column 'article' is empty"));
        assertTrue(errorWith("scope.csv", SCOPE, "S1,*,*,*,Y,Toy 1,").endsWith("line 2: column 'note' is empty"));
        assertTrue(errorWith("scope.csv", SCOPE, ",*,*,*,Y,Toy 1,toy row").endsWith("column 'row_id' is empty"));
        assertTrue(errorWith("scope.csv", SCOPE, "S1,OTHER,*,*,Y,Toy 1,toy row", "S1,EU_EEA_CH,*,*,N,Toy 2,toy row")
                .endsWith("scope.csv line 3: row id S1 appears twice"));
        assertTrue(errorWith("thresholds.csv", THRESHOLDS, "toy_wait_min,45,minutes,wait at or above,")
                .endsWith("thresholds.csv line 2: column 'source' is empty"));
        assertTrue(errorWith("care.csv", CARE).endsWith("care.csv: has a header row but no other row"));
    }

    @Test
    void loadingChecksStructureOnlyAndLeavesGapsAndOverlapsToTheAudit() {
        files.put("refund.csv", List.of(REFUND, "F1,DELAY,*,NONE,Toy 5,toy row", "F9,DELAY,Y,REFUND,Toy 7,toy row"));
        TableAudit.AuditResult result = TableAudit.audit(RulePack.load(write()).table("refund"));
        assertEquals(4, result.combinations());
        assertEquals(2, result.gaps().size());
        assertEquals("F9", result.overlaps().get(0).secondRowId());
    }

    @Test
    void withPatchChangesOneCellInANewPackAndLeavesTheOriginalAlone() {
        RulePack original = RulePack.load(write());
        RulePack longerWait = original.withPatch("thresholds.csv", "toy_wait_min", "value", "50");
        assertEquals(50, longerWait.thresholds().minutes("toy_wait_min"));
        assertEquals(3, longerWait.thresholds().days("toy_notice_days"));
        assertEquals(45, original.thresholds().minutes("toy_wait_min"));
        RulePack otherAnswer = original.withPatch("refund.csv", "F1", "refund", "REFUND_OR_REROUTE");
        assertEquals("REFUND_OR_REROUTE", otherAnswer.table("refund").rows().get(0).outcomes().get("refund"));
        assertEquals("NONE", original.table("refund").rows().get(0).outcomes().get("refund"));
        assertEquals(original.table("scope").rows(), otherAnswer.table("scope").rows());
        assertEquals(original.table("refund").rows().get(1), otherAnswer.table("refund").rows().get(1));
    }

    @Test
    void withPatchRefusesAnUnknownFileKeyOrColumnAndAValueThatBreaksTheStructure() {
        RulePack pack = RulePack.load(write());
        assertThrows(IllegalArgumentException.class, () -> pack.withPatch("luggage.csv", "F1", "refund", "NONE"));
        assertThrows(IllegalArgumentException.class, () -> pack.withPatch("refund.csv", "F7", "refund", "NONE"));
        assertThrows(IllegalArgumentException.class, () -> pack.withPatch("refund.csv", "F1", "mood", "glad"));
        RulePackException broken = assertThrows(RulePackException.class,
                () -> pack.withPatch("refund.csv", "F2", "event", "STRIKE"));
        assertTrue(broken.getMessage().contains("refund.csv line 3: row F2: column 'event' holds 'STRIKE'"));
        assertThrows(RulePackException.class, () -> pack.withPatch("thresholds.csv", "toy_wait_min", "source", ""));
    }

    private Path write() {
        try {
            Path dir = Files.createDirectories(temp.resolve("toy-pack"));
            for (Map.Entry<String, List<String>> file : files.entrySet()) {
                Files.write(dir.resolve(file.getKey()), file.getValue(), StandardCharsets.UTF_8);
            }
            return dir;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String loadError() {
        Path dir = write();
        return assertThrows(RulePackException.class, () -> RulePack.load(dir)).getMessage();
    }

    /** The message of the load error when one file of the toy pack is replaced by the lines given. */
    private String errorWith(String file, String... lines) {
        startFromAToyPackThatLoads();
        files.put(file, List.of(lines));
        return loadError();
    }
}

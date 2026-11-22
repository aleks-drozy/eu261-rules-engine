package rights.checks;

import java.util.ArrayList;
import java.util.List;
import rights.rules.DecisionTable;
import rights.rules.Row;
import rights.rules.RulePack;
import rights.rules.TableAudit;
import rights.rules.TableAudit.AuditResult;
import rights.rules.TableAudit.Overlap;
import rights.rules.TableSchemas;
import rights.rules.TableSchemas.Schema;

/** One check per decision table: every combination of bucket values matches exactly one row. */
final class TableChecks {

    private TableChecks() {
    }

    /** The requirement lists every row of the shipped table. The body audits the given engine's own table. */
    static List<Check> all(RulePack shipped) {
        List<Check> checks = new ArrayList<>();
        for (Schema schema : TableSchemas.all()) {
            String name = schema.name();
            List<String> rowIds = new ArrayList<>();
            for (Row row : shipped.table(name).rows()) {
                rowIds.add(name + "/" + row.id());
            }
            checks.add(new Check("TB-" + name, Technique.TABLE, String.join(";", rowIds),
                    engine -> audit(engine.rulePack().table(name))));
        }
        return checks;
    }

    private static CheckResult audit(DecisionTable table) {
        AuditResult result = TableAudit.audit(table);
        String counts = table.name() + ": " + result.combinations() + " combinations, gaps " + result.gaps().size()
                + ", overlaps " + result.overlaps().size();
        if (result.clean()) {
            return CheckResult.pass(counts);
        }
        if (!result.gaps().isEmpty()) {
            return CheckResult.fail(counts + ", no row matches " + result.gaps().get(0));
        }
        Overlap overlap = result.overlaps().get(0);
        return CheckResult.fail(counts + ", rows " + overlap.firstRowId() + " and " + overlap.secondRowId()
                + " both match " + overlap.combination());
    }
}

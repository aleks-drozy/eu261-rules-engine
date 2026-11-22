package rights.io;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Outcome;
import rights.model.Refund;

/** Loads the worked cases. The columns and the allowed values are described in docs/CASE_FORMAT.md. */
public final class CaseFile {

    /** One worked case: the facts, the answer its author expects, the citation and who wrote it. */
    public record CaseRow(CaseFacts facts, Outcome expected, String citation, String authoredBy) {

        /** Compares the four answers a case file can state. The distance and the trail are not compared. */
        public boolean matches(Outcome actual) {
            return expected.inScope() == actual.inScope()
                    && expected.compensationEur() == actual.compensationEur()
                    && expected.care() == actual.care()
                    && expected.refund() == actual.refund();
        }
    }

    private CaseFile() {
    }

    public static List<CaseRow> load(Path file) {
        List<CaseRow> cases = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (CsvRow row : Csv.rows(file)) {
            CaseFacts facts = facts(row);
            if (!ids.add(facts.id())) {
                throw row.error("case id " + facts.id() + " appears twice");
            }
            cases.add(new CaseRow(facts, expected(row), row.text("citation"), row.text("authored_by")));
        }
        return cases;
    }

    private static CaseFacts facts(CsvRow row) {
        Integer notice = null;
        if (row.has("notice_days")) {
            notice = row.wholeNumber("notice_days");
        }
        Double override = null;
        if (row.has("distance_km_override")) {
            override = row.decimal("distance_km_override");
        }
        CaseFacts facts = new CaseFacts(row.text("id"), row.choice("event", EventType.values()),
                row.text("origin"), row.text("destination"), row.yesNo("carrier_is_eu"),
                row.timestamp("sched_dep"), optionalTime(row, "actual_dep"),
                row.timestamp("sched_arr"), optionalTime(row, "actual_arr"), notice,
                optionalTime(row, "reroute_dep"), optionalTime(row, "reroute_arr"),
                row.yesNo("extraordinary"), override);
        checkShape(row, facts);
        return facts;
    }

    /** The expected answer has no distance and no trail, so they are 0 and empty. */
    private static Outcome expected(CsvRow row) {
        return new Outcome(row.yesNo("expected_in_scope"), row.wholeNumber("expected_compensation_eur"),
                row.choice("expected_care", Care.values()), row.choice("expected_refund", Refund.values()),
                0, List.of());
    }

    private static OffsetDateTime optionalTime(CsvRow row, String column) {
        return row.has(column) ? row.timestamp(column) : null;
    }

    /**
     * Refuses a row whose filled and empty cells do not fit its event type, and a row that breaks a value rule of
     * docs/CASE_FORMAT.md that would otherwise still get an answer (review findings of 2026-11-22).
     */
    private static void checkShape(CsvRow row, CaseFacts f) {
        boolean anyActual = f.actualDep() != null || f.actualArr() != null;
        boolean bothActual = f.actualDep() != null && f.actualArr() != null;
        boolean anyReroute = f.rerouteDep() != null || f.rerouteArr() != null;
        boolean bothReroute = f.rerouteDep() != null && f.rerouteArr() != null;
        if (f.event() == EventType.DELAY && (!bothActual || anyReroute || f.noticeDays() != null)) {
            throw row.error("a DELAY row needs actual_dep and actual_arr, and no notice_days or reroute times");
        }
        if (f.event() == EventType.CANCELLATION && (anyActual || f.noticeDays() == null || f.noticeDays() < 0)) {
            throw row.error("a CANCELLATION row needs notice_days of 0 or more, and no actual_dep or actual_arr");
        }
        if (anyReroute && !bothReroute) {
            throw row.error("reroute_dep and reroute_arr must both be filled or both be empty");
        }
        if (f.origin().equals(f.destination()) || (f.distanceKmOverride() != null && f.distanceKmOverride() <= 0)) {
            throw row.error("origin and destination must differ, and a distance_km_override must be above 0");
        }
        if (landsFirst(f.schedDep(), f.schedArr()) || landsFirst(f.actualDep(), f.actualArr())
                || landsFirst(f.rerouteDep(), f.rerouteArr())) {
            throw row.error("each arrival must be later than its departure");
        }
    }

    /** True when both times are given and the arrival is not later than the departure. */
    private static boolean landsFirst(OffsetDateTime departure, OffsetDateTime arrival) {
        return departure != null && arrival != null && !arrival.isAfter(departure);
    }
}

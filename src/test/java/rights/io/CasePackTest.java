package rights.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import rights.io.CaseFile.CaseRow;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Zone;

/**
 * Checks the shape and the coverage of the worked case pack, as far as the inputs alone can show it.
 * It does not judge any expected answer and it cannot see a distance band. The engine run does that later.
 */
class CasePackTest {

    private final List<CaseRow> cases = CaseFile.load(Path.of(DataPaths.CASES));
    private final AirportTable airports = AirportTable.load(Path.of(DataPaths.AIRPORTS));

    @Test
    void thePackHasAtLeastSixtyCasesWithUniqueIds() {
        Set<String> ids = new HashSet<>();
        for (CaseRow row : cases) {
            ids.add(row.facts().id());
        }
        assertTrue(cases.size() >= 60, "only " + cases.size() + " cases");
        assertEquals(cases.size(), ids.size(), "a case id is used twice");
    }

    @Test
    void everyRowUsesKnownAirportsAndCarriesACitationAndTheAuthorLabel() {
        List<String> codes = airports.codes();
        for (CaseRow row : cases) {
            CaseFacts f = row.facts();
            assertTrue(codes.contains(f.origin()), f.id() + " has an unknown origin " + f.origin());
            assertTrue(codes.contains(f.destination()), f.id() + " has an unknown destination " + f.destination());
            assertFalse(f.origin().equals(f.destination()), f.id() + " goes nowhere");
            assertFalse(row.citation().isBlank(), f.id() + " has no citation");
            assertTrue(row.citation().length() <= 200, f.id() + " has a citation over 200 characters");
            assertEquals("ai-case-author", row.authoredBy(), f.id());
        }
    }

    @Test
    void theCoverageListIsPresentAsFarAsTheInputsShow() {
        assertTrue(count(f -> in(f.origin()) && !in(f.destination())) >= 1, "no flight leaving the zone");
        assertTrue(count(f -> inbound(f) && f.carrierIsEu() && alsoOnNonEuCarrier(f)) >= 1,
                "no inbound route flown on both kinds of carrier");
        assertTrue(count(f -> airports.get(f.origin()).country().equals("GB") && !f.carrierIsEu()) >= 1,
                "no UK departure on a non-EU carrier");
        assertTrue(count(f -> route(f).equals("HEL-TFS") || route(f).equals("DUB-LCA")) >= 1,
                "no use of the two long routes that have both ends in the zone");
        assertTrue(count(f -> in(f.origin()) && late(f, true) >= 90 && late(f, true) <= 119) >= 2,
                "fewer than two departure delays of 90 to 119 minutes");
        assertTrue(count(f -> route(f).equals("DUB-MAD") && !f.extraordinary() && late(f, false) >= 180) >= 1,
                "no Dublin to Madrid delay of three hours or more at arrival");
    }

    private long count(Predicate<CaseFacts> wanted) {
        return cases.stream().filter(row -> wanted.test(row.facts())).count();
    }

    private boolean in(String code) {
        return airports.get(code).zone() == Zone.EU_EEA_CH;
    }

    private boolean inbound(CaseFacts f) {
        return !in(f.origin()) && in(f.destination());
    }

    /** True when the pack also holds this route on a carrier that is not an EU carrier. */
    private boolean alsoOnNonEuCarrier(CaseFacts f) {
        return count(g -> route(g).equals(route(f)) && !g.carrierIsEu()) >= 1;
    }

    private static String route(CaseFacts f) {
        return f.origin() + "-" + f.destination();
    }

    /** Minutes late at departure or at arrival, between instants. A cancelled flight gives -1. */
    private static long late(CaseFacts f, boolean atDeparture) {
        if (f.event() != EventType.DELAY) {
            return -1;
        }
        if (atDeparture) {
            return Duration.between(f.schedDep(), f.actualDep()).toMinutes();
        }
        return Duration.between(f.schedArr(), f.actualArr()).toMinutes();
    }
}

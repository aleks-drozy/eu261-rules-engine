package rights.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import rights.model.Airport;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Fired;
import rights.model.Outcome;
import rights.model.Refund;
import rights.model.Zone;

class EngineTest {

    private static final OffsetDateTime DEP = OffsetDateTime.parse("2025-05-13T10:00+01:00");
    private static final OffsetDateTime ARR = OffsetDateTime.parse("2025-05-13T13:45+02:00");

    private final Engine engine = EngineFactory.standard(Path.of(""));
    private final int compensatedDelay = engine.rulePack().thresholds().minutes("comp_delay_min");

    @Test
    void anInScopeDelayFiresOneRowInEachOfTheFourTablesWithItsArticle() {
        Outcome o = engine.decide(delay("DUB", "MAD", null));
        assertTrue(o.inScope());
        assertEquals(List.of("scope", "compensation", "care", "refund"), o.trail().stream().map(Fired::table).toList());
        for (Fired fired : o.trail()) {
            assertTrue(fired.article().contains("Art "), fired.toString());
        }
        assertEquals(new GreatCircle().km(engine.airports().get("DUB"), engine.airports().get("MAD")), o.distanceKm());
    }

    @Test
    void anOutOfScopeFlightStopsAfterTheScopeTableAndIsOwedNothing() {
        // A departure from a UK airport on a carrier not licensed in the zone.
        Outcome o = engine.decide(new CaseFacts("T", EventType.DELAY, "LHR", "CDG", false, DEP, DEP.plusHours(9),
                ARR, ARR.plusHours(9), null, null, null, false, null));
        assertEquals(new Outcome(false, 0, Care.NONE, Refund.NONE, o.distanceKm(), o.trail()), o);
        assertEquals(1, o.trail().size());
        assertEquals("scope", o.trail().get(0).table());
    }

    @Test
    void anOverrideDistanceReplacesTheWorkedOutOneAndCanMoveTheBand() {
        double km = engine.rulePack().thresholds().km("band_short_max_km") + 1.0;
        Outcome o = engine.decide(delay("DUB", "MAD", km));
        assertEquals(km, o.distanceKm());
        assertEquals("MEDIUM", engine.buckets(delay("DUB", "MAD", km)).get("band"));
        assertNotEquals(engine.decide(delay("DUB", "MAD", null)).trail().get(1).rowId(), o.trail().get(1).rowId());
    }

    @Test
    void withAirportsKeepsTheRulesAndLeavesTheFirstEngineAsItWas() {
        Airport extra = new Airport("XXX", "Invented test field", "IE", 53.0, -6.0, Zone.EU_EEA_CH);
        Engine wider = engine.withAirports(engine.airports().with(extra));
        assertSame(engine.rulePack(), wider.rulePack());
        assertEquals(engine.decide(delay("DUB", "MAD", null)), wider.decide(delay("DUB", "MAD", null)));
        assertTrue(wider.decide(delay("XXX", "MAD", null)).inScope());
        assertThrows(IllegalArgumentException.class, () -> engine.decide(delay("XXX", "MAD", null)));
    }

    private CaseFacts delay(String from, String to, Double km) {
        return new CaseFacts("T", EventType.DELAY, from, to, true, DEP, DEP.plusMinutes(compensatedDelay), ARR,
                ARR.plusMinutes(compensatedDelay), null, null, null, false, km);
    }
}

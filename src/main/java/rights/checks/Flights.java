package rights.checks;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Random;
import rights.engine.Engine;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.EventType;
import rights.model.Outcome;
import rights.model.Refund;

/**
 * Invented flights for the checks, and the one way a check compares an answer. The boundary flights all fly
 * Frankfurt to New York, which leaves the zone at one end only, so the injected distance alone sets the band.
 * The property checks draw random flights from here.
 */
final class Flights {

    static final String FROM = "FRA";
    static final String TO = "JFK";
    static final OffsetDateTime DEP = OffsetDateTime.parse("2025-03-12T10:00+01:00");
    static final OffsetDateTime ARR = OffsetDateTime.parse("2025-03-12T12:50-04:00");
    private static final OffsetDateTime START = OffsetDateTime.parse("2025-01-01T00:00Z");

    private Flights() {
    }

    /** A delay on the boundary route, late by the given minutes at departure and at arrival. */
    static CaseFacts delay(double km, int depLate, int arrLate) {
        return new CaseFacts("BV", EventType.DELAY, FROM, TO, true, DEP, DEP.plusMinutes(depLate), ARR,
                ARR.plusMinutes(arrLate), null, null, null, false, km);
    }

    /** A cancellation on the boundary route. A shift re-routes it onto the same flight that many minutes later. */
    static CaseFacts cancelled(double km, int noticeDays, Integer shift) {
        OffsetDateTime newDep = shift == null ? null : DEP.plusMinutes(shift);
        OffsetDateTime newArr = shift == null ? null : ARR.plusMinutes(shift);
        return new CaseFacts("BV", EventType.CANCELLATION, FROM, TO, true, DEP, null, ARR, null, noticeDays, newDep,
                newArr, false, km);
    }

    /** A delay on a real route, with every time written out as local time and offset. */
    static CaseFacts delayAt(String from, String to, String schedDep, String actualDep, String schedArr,
            String actualArr) {
        return new CaseFacts("TM", EventType.DELAY, from, to, true, OffsetDateTime.parse(schedDep),
                OffsetDateTime.parse(actualDep), OffsetDateTime.parse(schedArr), OffsetDateTime.parse(actualArr),
                null, null, null, false, null);
    }

    /**
     * A random invented flight between two different airports from the codes, at random times and UTC offsets
     * in 2025, for the property checks. One in three has an injected distance. Half the cancellations are re-routed.
     */
    static CaseFacts random(Random r, List<String> codes, boolean delayed) {
        String from = codes.get(r.nextInt(codes.size()));
        String to = codes.get(r.nextInt(codes.size()));
        while (to.equals(from)) {
            to = codes.get(r.nextInt(codes.size()));
        }
        OffsetDateTime dep = START.plusMinutes(r.nextInt(365 * 24 * 60)).withOffsetSameInstant(offset(r));
        OffsetDateTime arr = dep.plusMinutes(45 + r.nextInt(900)).withOffsetSameInstant(offset(r));
        boolean eu = r.nextBoolean();
        boolean extraordinary = r.nextInt(5) == 0;
        Double km = r.nextInt(3) == 0 ? Double.valueOf(100 + r.nextInt(12000)) : null;
        if (delayed) {
            int depLate = r.nextInt(600);
            return new CaseFacts("PR", EventType.DELAY, from, to, eu, dep, dep.plusMinutes(depLate), arr,
                    arr.plusMinutes(depLate - 60 + r.nextInt(121)), null, null, null, extraordinary, km);
        }
        int shift = r.nextInt(-300, 1441);
        boolean rerouted = r.nextBoolean();
        OffsetDateTime newDep = rerouted ? dep.plusMinutes(shift) : null;
        OffsetDateTime newArr = rerouted ? arr.plusMinutes(shift + r.nextInt(121)) : null;
        return new CaseFacts("PR", EventType.CANCELLATION, from, to, eu, dep, null, arr, null, r.nextInt(31), newDep,
                newArr, extraordinary, km);
    }

    private static ZoneOffset offset(Random r) {
        return ZoneOffset.ofHours(r.nextInt(-8, 10));
    }

    static CaseFacts withActualDep(CaseFacts f, OffsetDateTime actualDep) {
        return new CaseFacts(f.id(), f.event(), f.origin(), f.destination(), f.carrierIsEu(), f.schedDep(), actualDep,
                f.schedArr(), f.actualArr(), f.noticeDays(), f.rerouteDep(), f.rerouteArr(), f.extraordinary(),
                f.distanceKmOverride());
    }

    static CaseFacts withActualArr(CaseFacts f, OffsetDateTime actualArr) {
        return new CaseFacts(f.id(), f.event(), f.origin(), f.destination(), f.carrierIsEu(), f.schedDep(),
                f.actualDep(), f.schedArr(), actualArr, f.noticeDays(), f.rerouteDep(), f.rerouteArr(),
                f.extraordinary(), f.distanceKmOverride());
    }

    static CaseFacts withNotice(CaseFacts f, int noticeDays) {
        return new CaseFacts(f.id(), f.event(), f.origin(), f.destination(), f.carrierIsEu(), f.schedDep(),
                f.actualDep(), f.schedArr(), f.actualArr(), noticeDays, f.rerouteDep(), f.rerouteArr(),
                f.extraordinary(), f.distanceKmOverride());
    }

    static CaseFacts withExtraordinary(CaseFacts f, boolean extraordinary) {
        return new CaseFacts(f.id(), f.event(), f.origin(), f.destination(), f.carrierIsEu(), f.schedDep(),
                f.actualDep(), f.schedArr(), f.actualArr(), f.noticeDays(), f.rerouteDep(), f.rerouteArr(),
                extraordinary, f.distanceKmOverride());
    }

    /** An in-scope answer. Distance and trail are not compared, so they are left at 0 and empty. */
    static Outcome owed(int eur, Care care, Refund refund) {
        return new Outcome(true, eur, care, refund, 0, List.of());
    }

    /** Decides the case and compares in scope, amount, care and refund with the expected answer. */
    static CheckResult compare(Engine engine, String what, CaseFacts f, Outcome expected) {
        Outcome actual = engine.decide(f);
        boolean same = expected.inScope() == actual.inScope() && expected.compensationEur() == actual.compensationEur()
                && expected.care() == actual.care() && expected.refund() == actual.refund();
        if (same) {
            return CheckResult.pass(what + ": " + answer(actual));
        }
        return CheckResult.fail(what + ": expected " + answer(expected) + ", engine " + answer(actual));
    }

    static String answer(Outcome o) {
        return "in scope " + (o.inScope() ? "Y" : "N") + ", EUR " + o.compensationEur() + ", care " + o.care()
                + ", refund " + o.refund();
    }
}

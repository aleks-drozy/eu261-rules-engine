package rights.checks;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import rights.engine.Engine;
import rights.io.AirportTable;
import rights.model.Airport;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.Outcome;
import rights.model.Refund;
import rights.model.Zone;

/**
 * Seeded property checks: a plain loop over 2,000 random invented flights with a fixed seed. A failure names
 * the seed, the case number and the case. There is no shrinking and no generator library, so a failing case
 * is reported as drawn.
 */
final class PropertyChecks {

    static final long SEED = 20261122L;
    static final int TRIALS = 2000;
    private static final Set<Integer> AMOUNTS = Set.of(0, 125, 200, 250, 300, 400, 600);

    /** One trial: draw a case, try it on the engine, and say what went wrong, or return null. */
    private interface Trial {
        String run(Engine engine, Random random);
    }

    private PropertyChecks() {
    }

    static List<Check> all() {
        return List.of(
                property(1, "thresholds/comp_delay_min;thresholds/comp_delay_full_long_min",
                        "a later arrival does not lower the amount", PropertyChecks::laterArrival),
                property(2, "thresholds/notice_full_days;thresholds/notice_mid_days",
                        "shorter notice does not lower the amount", PropertyChecks::shorterNotice),
                property(3, "compensation/CP01", "the extraordinary flag does not raise the amount or change care"
                        + " or refund", PropertyChecks::extraordinaryFlag),
                property(4, "scope/SC3;scope/SC4", "a flight out of scope is owed nothing", PropertyChecks::outOfScope),
                property(5, "general/allowed-amounts", "the amount is one of the seven allowed amounts",
                        PropertyChecks::allowedAmount),
                property(6, "thresholds/care_delay_short_min;thresholds/care_delay_medium_min;"
                        + "thresholds/care_delay_long_min", "a later departure does not lower the care",
                        PropertyChecks::laterDeparture),
                property(7, "general/same-answer-for-same-facts", "the same facts give the same answer",
                        PropertyChecks::sameAnswer),
                property(8, "general/unrelated-airport", "adding an unrelated airport changes nothing",
                        PropertyChecks::unrelatedAirport));
    }

    private static Check property(int number, String requirement, String claim, Trial trial) {
        long seed = SEED + number;
        return new Check(String.format(Locale.ROOT, "PR-%02d", number), Technique.PROPERTY, requirement, engine -> {
            Random random = new Random(seed);
            for (int i = 1; i <= TRIALS; i++) {
                String where = claim + ": seed " + seed + ", case " + i + " of " + TRIALS + ": ";
                try {
                    String problem = trial.run(engine, random);
                    if (problem != null) {
                        return CheckResult.fail(where + problem);
                    }
                } catch (RuntimeException e) {
                    return CheckRunner.error(where, e);
                }
            }
            return CheckResult.pass(claim + ": no failure found in " + TRIALS + " seeded cases, seed " + seed);
        });
    }

    private static String laterArrival(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), true);
        CaseFacts later = Flights.withActualArr(f, f.actualArr().plusMinutes(1 + random.nextInt(300)));
        int before = engine.decide(f).compensationEur();
        int after = engine.decide(later).compensationEur();
        return after >= before ? null : "EUR " + before + " fell to EUR " + after + " with arrival " + later.actualArr()
                + " for " + f;
    }

    private static String shorterNotice(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), false);
        CaseFacts shorter = Flights.withNotice(f, random.nextInt(f.noticeDays() + 1));
        int before = engine.decide(f).compensationEur();
        int after = engine.decide(shorter).compensationEur();
        return after >= before ? null : "EUR " + before + " fell to EUR " + after + " with notice "
                + shorter.noticeDays() + " for " + f;
    }

    private static String extraordinaryFlag(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), random.nextBoolean());
        Outcome plain = engine.decide(Flights.withExtraordinary(f, false));
        Outcome flagged = engine.decide(Flights.withExtraordinary(f, true));
        boolean fine = flagged.inScope() == plain.inScope() && flagged.compensationEur() <= plain.compensationEur()
                && flagged.care() == plain.care() && flagged.refund() == plain.refund();
        return fine ? null : "flagged " + Flights.answer(flagged) + ", not flagged " + Flights.answer(plain)
                + " for " + f;
    }

    /** Leaves from outside the zone, and lands outside it or flies a carrier not licensed in it (Art 3(1)). */
    private static String outOfScope(Engine engine, Random random) {
        AirportTable airports = engine.airports();
        for (int tries = 0; tries < 1000; tries++) {
            CaseFacts f = Flights.random(random, engine.airports().codes(), random.nextBoolean());
            boolean fromZone = airports.get(f.origin()).zone() == Zone.EU_EEA_CH;
            boolean toZone = airports.get(f.destination()).zone() == Zone.EU_EEA_CH;
            if (!fromZone && !(toZone && f.carrierIsEu())) {
                Outcome o = engine.decide(f);
                boolean nothing = !o.inScope() && o.compensationEur() == 0 && o.care() == Care.NONE
                        && o.refund() == Refund.NONE;
                return nothing ? null : "expected out of scope and nothing owed, engine " + Flights.answer(o)
                        + " for " + f;
            }
        }
        return "no flight out of scope could be drawn from the airport table";
    }

    private static String allowedAmount(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), random.nextBoolean());
        int eur = engine.decide(f).compensationEur();
        return AMOUNTS.contains(eur) ? null : "EUR " + eur + " is not an allowed amount, for " + f;
    }

    /** Care values are declared from least to most, so a later departure may only move up the list. */
    private static String laterDeparture(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), true);
        CaseFacts later = Flights.withActualDep(f, f.actualDep().plusMinutes(1 + random.nextInt(300)));
        Care before = engine.decide(f).care();
        Care after = engine.decide(later).care();
        return after.compareTo(before) >= 0 ? null : before + " fell to " + after + " with departure "
                + later.actualDep() + " for " + f;
    }

    private static String sameAnswer(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), random.nextBoolean());
        Outcome first = engine.decide(f);
        Outcome second = engine.decide(f);
        return first.equals(second) ? null : "first " + first + ", then " + second + " for " + f;
    }

    private static String unrelatedAirport(Engine engine, Random random) {
        CaseFacts f = Flights.random(random, engine.airports().codes(), random.nextBoolean());
        Airport extra = new Airport("ZZZ", "Invented airport", "ZZ", random.nextDouble(-90, 90),
                random.nextDouble(-180, 180), random.nextBoolean() ? Zone.EU_EEA_CH : Zone.OTHER);
        Outcome before = engine.decide(f);
        Outcome after = engine.withAirports(engine.airports().with(extra)).decide(f);
        return before.equals(after) ? null : "before " + before + ", after adding " + extra + ": " + after
                + " for " + f;
    }
}

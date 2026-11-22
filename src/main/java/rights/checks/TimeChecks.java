package rights.checks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import rights.model.CaseFacts;
import rights.model.Care;
import rights.model.Outcome;
import rights.model.Refund;

/**
 * Times written at different UTC offsets. A delay is the time between two instants, so local clock arithmetic
 * gives a wrong answer here. Overnight is read on the local calendar date of the departure airport (I7).
 */
final class TimeChecks {

    private TimeChecks() {
    }

    static List<Check> all() {
        List<Check> c = new ArrayList<>();
        add(c, "general/delays-on-instants;thresholds/comp_delay_min",
                "actual arrival written in UTC, 3h00 late between instants and 1h00 on the two clocks",
                Flights.delayAt("DUB", "MAD", "2025-05-13T10:00+01:00", "2025-05-13T10:30+01:00",
                        "2025-05-13T13:45+02:00", "2025-05-13T14:45Z"),
                Flights.owed(250, Care.NONE, Refund.NONE));
        add(c, "general/delays-on-instants;thresholds/care_delay_short_min",
                "actual departure written in UTC, 2h00 late between instants and 1h00 on the two clocks",
                Flights.delayAt("DUB", "MAD", "2025-05-13T10:00+01:00", "2025-05-13T11:00Z",
                        "2025-05-13T13:45+02:00", "2025-05-13T15:30+02:00"),
                Flights.owed(0, Care.MEALS_AND_CALLS, Refund.NONE));
        add(c, "general/delays-on-instants;thresholds/comp_delay_min",
                "night the clocks go back in Madrid, arrival 3h00 late and 2h00 on the local clock",
                Flights.delayAt("DUB", "MAD", "2025-10-25T22:30+01:00", "2025-10-25T23:00+01:00",
                        "2025-10-26T02:15+02:00", "2025-10-26T04:15+01:00"),
                Flights.owed(250, Care.NONE, Refund.NONE));
        add(c, "general/delays-on-instants;thresholds/care_delay_short_min",
                "night the clocks go forward in Dublin, departure 1h59 late and 2h59 on the local clock",
                Flights.delayAt("DUB", "MAD", "2025-03-30T00:30Z", "2025-03-30T03:29+01:00",
                        "2025-03-30T05:00+02:00", "2025-03-30T06:59+02:00"),
                Flights.owed(0, Care.NONE, Refund.NONE));
        add(c, "general/overnight-local-date;care/CA04",
                "new departure 23:59 on the same local date, no hotel",
                Flights.delayAt("DUB", "MAD", "2025-05-13T21:00+01:00", "2025-05-13T23:59+01:00",
                        "2025-05-14T00:45+02:00", "2025-05-14T03:44+02:00"),
                Flights.owed(0, Care.MEALS_AND_CALLS, Refund.NONE));
        add(c, "general/overnight-local-date;care/CA05",
                "new departure 00:01 on the next local date, hotel added",
                Flights.delayAt("DUB", "MAD", "2025-05-13T21:00+01:00", "2025-05-14T00:01+01:00",
                        "2025-05-14T00:45+02:00", "2025-05-14T03:46+02:00"),
                Flights.owed(250, Care.MEALS_CALLS_AND_HOTEL, Refund.NONE));
        add(c, "general/overnight-local-date;care/CA08",
                "new departure 23:30 local west of UTC, already the next day in UTC, no hotel",
                Flights.delayAt("JFK", "FRA", "2025-06-10T19:00-04:00", "2025-06-10T23:30-04:00",
                        "2025-06-11T08:00+02:00", "2025-06-11T12:30+02:00"),
                Flights.owed(600, Care.MEALS_AND_CALLS, Refund.NONE));
        return c;
    }

    private static void add(List<Check> checks, String requirement, String what, CaseFacts f, Outcome expected) {
        String id = String.format(Locale.ROOT, "TM-%02d", checks.size() + 1);
        checks.add(new Check(id, Technique.TIME, requirement, engine -> Flights.compare(engine, what, f, expected)));
    }
}

package rights.model;

import java.time.OffsetDateTime;

/**
 * The facts of one single-leg flight, as a person would state them.
 *
 * <p>Each time is the local time at the airport where it happens, with its UTC offset. These fields may be null:
 * actualDep and actualArr (a cancelled flight has none), noticeDays (a delay has none), rerouteDep and
 * rerouteArr (no re-routing was taken) and distanceKmOverride (the distance is worked out from the airports).
 */
public record CaseFacts(String id, EventType event, String origin, String destination, boolean carrierIsEu,
        OffsetDateTime schedDep, OffsetDateTime actualDep, OffsetDateTime schedArr, OffsetDateTime actualArr,
        Integer noticeDays, OffsetDateTime rerouteDep, OffsetDateTime rerouteArr, boolean extraordinary,
        Double distanceKmOverride) {
}

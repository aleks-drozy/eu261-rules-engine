package rights;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Denied boarding (Art 4) is not modelled by the engine. This stub is the one skipped test in the build. The
 * three cases below are the starting point for a test written by hand. Each one still needs a decision on how
 * the engine should take the facts in, because the case format has no denied boarding event.
 */
class DeniedBoardingStubTest {

    @Test
    @Disabled("Left for Alex to write by hand: Article 4 denied boarding. See CHEAT_SHEET.md, drill 1.")
    void deniedBoarding() {
        // Case 1: Dublin to Madrid, a SHORT band flight. The passenger has a confirmed reservation, presents on
        // time and is refused boarding against their will because the flight is overbooked. Expected: Art 4(3)
        // gives compensation under Art 7 (the SHORT amount), assistance under Art 8 (refund or re-routing) and
        // care under Art 9.
        //
        // Case 2: the same flight, but the passenger volunteers to give up the seat in exchange for benefits
        // agreed with the carrier. Expected: Art 4(1) gives the agreed benefits and assistance under Art 8, and
        // no compensation under Art 7 as of right.
        //
        // Case 3: the same flight, but boarding is refused because the passenger's travel documentation is not
        // adequate. Expected: this is not denied boarding as defined in Art 2(j), which excludes reasonable
        // grounds such as health, safety, security or inadequate travel documentation, so nothing is owed under
        // Art 4.
    }
}

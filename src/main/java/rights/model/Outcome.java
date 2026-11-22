package rights.model;

import java.util.List;

/** The answer for one case. The trail lists the table rows behind it, in the order they were used. */
public record Outcome(boolean inScope, int compensationEur, Care care, Refund refund, double distanceKm,
        List<Fired> trail) {

    public Outcome {
        trail = List.copyOf(trail);
    }
}

package rights.model;

/** Whether the passenger may ask for the ticket price back, or choose between that and re-routing. */
public enum Refund {
    NONE,
    REFUND,
    REFUND_OR_REROUTE
}

package rights.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import rights.io.AirportTable;
import rights.model.Care;
import rights.model.CaseFacts;
import rights.model.Fired;
import rights.model.Outcome;
import rights.model.Refund;
import rights.rules.Row;
import rights.rules.RulePack;
import rights.rules.TableEvaluator;
import rights.rules.TableSchemas;
import rights.rules.TableSchemas.Schema;

/**
 * Decides one case: works out the distance and the buckets, then asks each decision table for its one row.
 * The scope table is asked first. An out of scope flight stops there and is owed nothing.
 */
public final class Engine {

    private final RulePack pack;
    private final AirportTable airports;
    private final DistanceCalculator distance;
    private final Bucketer bucketer;
    private final TableEvaluator evaluator;

    public Engine(RulePack pack, AirportTable airports, DistanceCalculator distance, Bucketer bucketer,
            TableEvaluator evaluator) {
        this.pack = pack;
        this.airports = airports;
        this.distance = distance;
        this.bucketer = bucketer;
        this.evaluator = evaluator;
    }

    public Outcome decide(CaseFacts f) {
        double km = distanceKm(f);
        Map<String, String> buckets = bucketer.buckets(f, pack.thresholds(), km, airports);
        List<Fired> trail = new ArrayList<>();
        Row scope = consult(TableSchemas.SCOPE_TABLE, buckets, trail);
        if (!scope.outcomes().get(TableSchemas.IN_SCOPE).equals(TableSchemas.YES)) {
            return new Outcome(false, 0, Care.NONE, Refund.NONE, km, trail);
        }
        Row compensation = consult(TableSchemas.COMPENSATION_TABLE, buckets, trail);
        Row care = consult(TableSchemas.CARE_TABLE, buckets, trail);
        Row refund = consult(TableSchemas.REFUND_TABLE, buckets, trail);
        int amount = Integer.parseInt(compensation.outcomes().get(TableSchemas.AMOUNT_EUR));
        return new Outcome(true, amount, Care.valueOf(care.outcomes().get(TableSchemas.CARE)),
                Refund.valueOf(refund.outcomes().get(TableSchemas.REFUND)), km, trail);
    }

    /** The bucket values the tables are asked with for this case, as decide works them out. */
    public Map<String, String> buckets(CaseFacts f) {
        return bucketer.buckets(f, pack.thresholds(), distanceKm(f), airports);
    }

    public RulePack rulePack() {
        return pack;
    }

    public AirportTable airports() {
        return airports;
    }

    /** The same engine over another airport table. The other four parts are kept as they are. */
    public Engine withAirports(AirportTable other) {
        return new Engine(pack, other, distance, bucketer, evaluator);
    }

    /** A distance given with the case replaces the one worked out from the airports. */
    private double distanceKm(CaseFacts f) {
        if (f.distanceKmOverride() != null) {
            return f.distanceKmOverride();
        }
        return distance.km(airports.get(f.origin()), airports.get(f.destination()));
    }

    private Row consult(Schema schema, Map<String, String> buckets, List<Fired> trail) {
        Row row = evaluator.evaluate(pack.table(schema.name()), buckets);
        trail.add(new Fired(schema.name(), row.id(), row.article(), row.note()));
        return row;
    }
}

package rights.rules;

import java.util.ArrayList;
import java.util.List;
import rights.model.Care;
import rights.model.EventType;
import rights.model.Refund;
import rights.model.Zone;
import rights.rules.DecisionTable.Column;

/**
 * The column names of the four decision tables and the bucket values each column may hold. This is the
 * vocabulary the rule files and the bucketer share: the files use these words in their cells and the
 * bucketer produces them. It holds no rule: no threshold, no amount, and nothing about which combination
 * leads to which outcome. The hours and days inside some bucket names are labels only. The numbers behind
 * them are read from the thresholds file.
 */
public final class TableSchemas {

    /** One table: its name, its condition columns and its outcome columns. The file is the name plus .csv. */
    public record Schema(String name, List<Column> conditions, List<Column> outcomes) {

        public String file() {
            return name + ".csv";
        }
    }

    // Columns every table file has beside its own condition and outcome columns.
    public static final String ROW_ID = "row_id";
    public static final String ARTICLE = "article";
    public static final String NOTE = "note";

    // Condition columns.
    public static final String DEPARTS_ZONE = "departs_zone";
    public static final String ARRIVES_ZONE = "arrives_zone";
    public static final String CARRIER_IS_EU = "carrier_is_eu";
    public static final String EVENT = "event";
    public static final String BAND = "band";
    public static final String EXTRAORDINARY = "extraordinary";
    public static final String DELAY_BUCKET = "delay_bucket";
    public static final String NOTICE_BUCKET = "notice_bucket";
    public static final String REROUTE_EXEMPT = "reroute_exempt";
    public static final String REROUTE_REDUCTION = "reroute_reduction";
    public static final String DEP_DELAY_BUCKET = "dep_delay_bucket";
    public static final String REROUTED = "rerouted";
    public static final String OVERNIGHT = "overnight";
    public static final String DEP_DELAY_GE_5H = "dep_delay_ge_5h";

    // Outcome columns.
    public static final String IN_SCOPE = "in_scope";
    public static final String AMOUNT_EUR = "amount_eur";
    public static final String CARE = "care";
    public static final String REFUND = "refund";

    // Bucket values. A Java name cannot start with a digit, so each has the name of its column in front.
    public static final String YES = "Y";
    public static final String NO = "N";
    public static final String BAND_SHORT = "SHORT";
    public static final String BAND_MEDIUM = "MEDIUM";
    public static final String BAND_LONG = "LONG";
    public static final String DELAY_LT_3H = "LT_3H";
    public static final String DELAY_3H_TO_LT_4H = "3H_TO_LT_4H";
    public static final String DELAY_GE_4H = "GE_4H";
    public static final String NOTICE_GE_14D = "GE_14D";
    public static final String NOTICE_D7_TO_13 = "D7_TO_13";
    public static final String NOTICE_LT_7D = "LT_7D";
    public static final String DEP_LT_2H = "LT_2H";
    public static final String DEP_2H_TO_LT_3H = "2H_TO_LT_3H";
    public static final String DEP_3H_TO_LT_4H = "3H_TO_LT_4H";
    public static final String DEP_GE_4H = "GE_4H";

    public static final List<String> YES_NO = List.of(YES, NO);
    public static final List<String> ZONES = names(Zone.values());
    public static final List<String> EVENTS = names(EventType.values());
    public static final List<String> BANDS = List.of(BAND_SHORT, BAND_MEDIUM, BAND_LONG);
    public static final List<String> DELAY_BUCKETS = List.of(DELAY_LT_3H, DELAY_3H_TO_LT_4H, DELAY_GE_4H);
    public static final List<String> NOTICE_BUCKETS = List.of(NOTICE_GE_14D, NOTICE_D7_TO_13, NOTICE_LT_7D);
    public static final List<String> DEP_DELAY_BUCKETS =
            List.of(DEP_LT_2H, DEP_2H_TO_LT_3H, DEP_3H_TO_LT_4H, DEP_GE_4H);

    /** An outcome column with this empty list holds a whole number of 0 or more. Which numbers is rule content. */
    public static final List<String> WHOLE_NUMBER = List.of();

    public static final Schema SCOPE_TABLE = new Schema("scope",
            List.of(new Column(DEPARTS_ZONE, ZONES), new Column(ARRIVES_ZONE, ZONES),
                    new Column(CARRIER_IS_EU, YES_NO)),
            List.of(new Column(IN_SCOPE, YES_NO)));

    public static final Schema COMPENSATION_TABLE = new Schema("compensation",
            List.of(new Column(EVENT, EVENTS), new Column(BAND, BANDS), new Column(EXTRAORDINARY, YES_NO),
                    new Column(DELAY_BUCKET, DELAY_BUCKETS), new Column(NOTICE_BUCKET, NOTICE_BUCKETS),
                    new Column(REROUTE_EXEMPT, YES_NO), new Column(REROUTE_REDUCTION, YES_NO)),
            List.of(new Column(AMOUNT_EUR, WHOLE_NUMBER)));

    public static final Schema CARE_TABLE = new Schema("care",
            List.of(new Column(EVENT, EVENTS), new Column(BAND, BANDS),
                    new Column(DEP_DELAY_BUCKET, DEP_DELAY_BUCKETS), new Column(REROUTED, YES_NO),
                    new Column(OVERNIGHT, YES_NO)),
            List.of(new Column(CARE, names(Care.values()))));

    public static final Schema REFUND_TABLE = new Schema("refund",
            List.of(new Column(EVENT, EVENTS), new Column(DEP_DELAY_GE_5H, YES_NO)),
            List.of(new Column(REFUND, names(Refund.values()))));

    private TableSchemas() {
    }

    /** The four tables, in the order the engine consults them. */
    public static List<Schema> all() {
        return List.of(SCOPE_TABLE, COMPENSATION_TABLE, CARE_TABLE, REFUND_TABLE);
    }

    private static List<String> names(Enum<?>[] values) {
        List<String> names = new ArrayList<>();
        for (Enum<?> value : values) {
            names.add(value.name());
        }
        return names;
    }
}

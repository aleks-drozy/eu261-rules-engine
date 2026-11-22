package rights.io;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rights.model.Airport;
import rights.model.Zone;

/** The airports the cases may use, looked up by code. A table is never changed after it is built. */
public final class AirportTable {

    private final Map<String, Airport> byCode;

    private AirportTable(Map<String, Airport> byCode) {
        this.byCode = byCode;
    }

    /** Reads the airport file. Columns: code, name, country, lat, lon, zone. */
    public static AirportTable load(Path file) {
        Map<String, Airport> byCode = new LinkedHashMap<>();
        for (CsvRow row : Csv.rows(file)) {
            Airport airport = new Airport(row.text("code"), row.text("name"), row.text("country"),
                    row.decimal("lat"), row.decimal("lon"), row.choice("zone", Zone.values()));
            if (Math.abs(airport.lat()) > 90 || Math.abs(airport.lon()) > 180) {
                throw row.error("latitude or longitude is out of range for airport " + airport.code());
            }
            if (byCode.put(airport.code(), airport) != null) {
                throw row.error("airport code " + airport.code() + " appears twice");
            }
        }
        return new AirportTable(byCode);
    }

    /** The airport with this code. An unknown code is an error, never a null. */
    public Airport get(String code) {
        Airport airport = byCode.get(code);
        if (airport == null) {
            throw new IllegalArgumentException("unknown airport code: " + code);
        }
        return airport;
    }

    /** A new table with one more airport. This table is left as it was. */
    public AirportTable with(Airport extra) {
        if (byCode.containsKey(extra.code())) {
            throw new IllegalArgumentException("airport code already in the table: " + extra.code());
        }
        Map<String, Airport> copy = new LinkedHashMap<>(byCode);
        copy.put(extra.code(), extra);
        return new AirportTable(copy);
    }

    /** Every code, in file order, with added airports last. */
    public List<String> codes() {
        return new ArrayList<>(byCode.keySet());
    }
}

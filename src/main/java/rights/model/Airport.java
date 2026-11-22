package rights.model;

/** One row of the airport file. Latitude and longitude are in decimal degrees. */
public record Airport(String code, String name, String country, double lat, double lon, Zone zone) {
}

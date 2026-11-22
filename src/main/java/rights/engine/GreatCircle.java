package rights.engine;

import rights.model.Airport;

/** The great circle distance (Art 7(4)), worked out with the haversine formula. */
public final class GreatCircle implements DistanceCalculator {

    /** A rounded mean radius of the Earth. The choice is entry I10 of the interpretation log in DECISIONS.md. */
    public static final double EARTH_RADIUS_KM = 6371.0;

    @Override
    public double km(Airport a, Airport b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double halfLat = Math.sin((lat2 - lat1) / 2);
        double halfLon = Math.sin(Math.toRadians(b.lon() - a.lon()) / 2);
        double h = halfLat * halfLat + Math.cos(lat1) * Math.cos(lat2) * halfLon * halfLon;
        // Rounding can push h a hair over 1 for two points on opposite sides of the Earth.
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(Math.min(1.0, h)));
    }
}

package rights.planted;

import rights.engine.DistanceCalculator;
import rights.engine.GreatCircle;
import rights.model.Airport;

/**
 * Planted bug C02, deliberately wrong. Kind: a distance calculation error. A copy of the normal haversine with a
 * copy-paste slip: the cosine of the first latitude is used twice, where the formula needs the cosines of both
 * latitudes. The error is small when the two airports are at about the same latitude and grows with the
 * difference, and the distance from A to B is no longer the distance from B to A.
 */
public final class LatitudeTypoGreatCircle implements DistanceCalculator {

    @Override
    public double km(Airport a, Airport b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double halfLat = Math.sin((lat2 - lat1) / 2);
        double halfLon = Math.sin(Math.toRadians(b.lon() - a.lon()) / 2);
        double h = halfLat * halfLat + Math.cos(lat1) * Math.cos(lat1) * halfLon * halfLon;
        return 2 * GreatCircle.EARTH_RADIUS_KM * Math.asin(Math.sqrt(Math.min(1.0, h)));
    }
}

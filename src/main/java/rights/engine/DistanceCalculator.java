package rights.engine;

import rights.model.Airport;

/** Works out the distance between two airports, in kilometres. */
public interface DistanceCalculator {

    double km(Airport a, Airport b);
}

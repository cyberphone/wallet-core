package org.webpki.wallet_core;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORFloat;
import org.webpki.cbor.CBORObject;

/**
 * The <code>Location</code> array holds latitude and longitude.
 */
public class Location extends TwoArray{

    private double latitude;
    /**
     * Get latitude. 
     * @return Latitude.
     */
    public double getLatitude() {
        return latitude;
    }

    private double longitude;
    /**
     * Get longitude.
     * @return Longitude.
     */
    public double getLongitude() {
        return longitude;
    }

    double getFloat(int index) {
        return arrayObject.get(index).getFloat64();
    }

    /**
     * Constructor.
     * @param latitude See: ${SignedAuthorization.LOCATION_NAME}.
     * @param longitude See: ${SignedAuthorization.LOCATION_NAME}.
     */
    public Location(double latitude, double longitude) {
        this(new CBORArray()
            .add(new CBORFloat(latitude)).add(new CBORFloat(longitude)));
    }

    Location(CBORObject cborObject) {
        super(cborObject);
        latitude = getFloat(0);
        longitude = getFloat(1);
    }
}

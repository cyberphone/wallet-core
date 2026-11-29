package org.webpki.wallet_core;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORFloat;
import org.webpki.cbor.CBORObject;

public class Location extends TwoArray{

    private double latitude;
    public double getLatitude() {
        return latitude;
    }

    private double longitude;
    public double getLongitude() {
        return longitude;
    }

    double getFloat(int index) {
        return arrayObject.get(index).getFloat64();
    }

    Location(CBORObject cborObject) {
        super(cborObject);
        latitude = getFloat(0);
        longitude = getFloat(1);
    }

    public Location(double latitude, double longitude) {
        super(new CBORArray()
            .add(new CBORFloat(latitude)).add(new CBORFloat(longitude)));
    }
}

package org.webpki.wallet_core;

import java.util.regex.Pattern;

import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

abstract class MapCommon extends TableExecutor {

    CBORMap mapObject;

    MapCommon(CBORObject cborObject) {
        if (cborObject != null) {
            mapObject = cborObject.getMap();
        }
    }

    /**
     * Get the underlying <code>map</code> as CBOR.
     * 
     * @return {@link CBORMap}
     */
    public CBORMap getEncoded() {
        return mapObject;
    }

    CBORObject getObject(CBORInt key) {
        return mapObject.get(key);
    }

    String getMapString(CBORInt key, Pattern pattern) {
        return MessageCommon.checkString(getObject(key).getString(), pattern);
    }
}

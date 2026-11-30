package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;

abstract class TwoArray {

    CBORArray arrayObject;

    /**
     * Get the underlying <code>array</code> as CBOR.
     * 
     * @return {@link CBORArray}
     */
    public CBORArray getEncoded() {
        return arrayObject;
    }

    TwoArray(CBORObject cborObject) {
        arrayObject = new CBORArray();
        for (CBORObject element : getArray(cborObject, 2)) {
            arrayObject.add(element);
        }
    }

    String getString(int index) {
        return getAnyString(arrayObject.get(index));
    }

    static CBORArray putTwoStrings(String first, String second) {
        return new CBORArray()
            .add(new CBORString(first))
            .add(new CBORString(second));
    }
}

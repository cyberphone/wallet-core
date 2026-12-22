package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;
import static org.webpki.wallet_core.WalletConstants.*;


import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;

/**
 * The <code>AuthorizationRequestEncoder</code> class in used by the requester (Payee)
 * for invoking the wallet.  See: ${wallet-initiation}.
 <div>@Sample@</div>
 */
public class AuthorizationRequestEncoder {

    private CBORObject authorizationRequest;
    /**
     * Create <code>Authorization Request</code> object.
     * @return Request encoded as {@link CBORObject}.
     */
    public CBORObject encode() {
        return authorizationRequest;
    }

    CBORMap cborMap = new CBORMap();

    void arrayOfStrings(CBORInt label, String[] stringArray, int max) {
       if (stringArray.length == 0 || stringArray.length > max) {
            walletError(ERROR_ARRAY_SIZE_OUT_OF_RANGE, stringArray.length);
        }
        var array = new CBORArray();
        for (String element : checkForDuplicates(stringArray)) {
            array.add(new CBORString(checkString(element, ANY_STRING_PATTERN)));
        }
        cborMap.set(label, array);
    }
    
    /**
     * Constructor.
     * @param paymentRequest See: ${AuthorizationRequestDecoder.PAYMENT_REQUEST_NAME}.
     * @param supportedNetworks See: ${AuthorizationRequestDecoder.PAYMENT_NETWORKS_NAME}.
     * @param authzMethods See: ${AuthorizationRequestDecoder.AUTHZ_METHODS_NAME}.
     * @param optionalReceiptUrl See: ${AuthorizationRequestDecoder.RECEIPT_URL_NAME}.
     */
    public AuthorizationRequestEncoder(PaymentRequest paymentRequest,
                                       String[] supportedNetworks,
                                       String[] authzMethods,
                                       String optionalReceiptUrl) {
        cborMap.set(PAYMENT_REQUEST_LBL, paymentRequest.mapObject);
        arrayOfStrings(PAYMENT_NETWORKS_LBL, supportedNetworks, MAX_SUPPORTED_NETWORKS);
        arrayOfStrings(AUTHZ_METHODS_LBL, authzMethods, MAX_SUPPORTED_NETWORKS);
        if (optionalReceiptUrl != null) {
            cborMap.set(RECEIPT_URL_LBL, 
                        new CBORString(checkString(optionalReceiptUrl, URL_PATH_PATTERN)));
        }
        authorizationRequest = new CBORTag(AUTHZ_REQUEST_ID, cborMap);
    }
}

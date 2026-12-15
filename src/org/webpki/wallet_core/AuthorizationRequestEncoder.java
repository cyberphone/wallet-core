package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;

import org.webpki.util.Base64URL;

/**
 * The <code>AuthorizationRequestEncoder</code> class in used by the requester (Payee)
 * for invoking the wallet.  See: ${wallet-initiation}.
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

    /**
     * Create <code>Authorization Request</code> object.
     * @return Request encoded as <code>Base64Url</code>.
     */
    public String toBase64Url() {
        return Base64URL.encode(authorizationRequest.encode());
    }
    
    /**
     * Constructor.
     * @param paymentRequest See: ${AuthorizationRequestDecoder.PAYMENT_REQUEST_NAME}.
     * @param supportedNetworks See: ${AuthorizationRequestDecoder.SUPPORTED_NETWORKS_NAME}.
     * @param optionalReceiptUrl See: ${AuthorizationRequestDecoder.RECEIPT_URL_NAME}.
     */
    public AuthorizationRequestEncoder(PaymentRequest paymentRequest,
                                       String[] supportedNetworks,
                                       String optionalReceiptUrl) {
        var cborMap = new CBORMap();
        cborMap.set(PAYMENT_REQUEST_LBL, paymentRequest.mapObject);
        if (supportedNetworks.length == 0 || supportedNetworks.length > MAX_SUPPORTED_NETWORKS) {
            walletError(ERROR_ARRAY_SIZE_OUT_OF_RANGE, supportedNetworks.length);
        }
        var array = new CBORArray();
        for (String network : supportedNetworks) {
            array.add(new CBORString(checkString(network, ANY_STRING_PATTERN)));
        }
        cborMap.set(SUPPORTED_NETWORKS_LBL, array);
        if (optionalReceiptUrl != null) {
            cborMap.set(RECEIPT_URL_LBL, 
                        new CBORString(checkString(optionalReceiptUrl, URL_PATH_PATTERN)));
        }
        authorizationRequest = new CBORTag(AUTHZ_REQUEST_ID, cborMap);
    }
}

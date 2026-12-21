package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;
import static org.webpki.wallet_core.WalletConstants.*;

import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORTag;

/**
 * The <code>AuthorizationRequestDecoder</code> class is used by the wallet for
 * decoding merchant (Payee) authorization requests.
 * After <i>sucessfull</i> decoding, the data is used by the wallet for
 * UI generation, credential selection, and (after authorization by the Payer),
 * for creating a matching authorization response object.  See: ${wallet-request-ui}.
 <div>@Sample@</div>
 */
public class AuthorizationRequestDecoder extends TableExecutor{

    private PaymentRequest paymentRequest;
    /**
     * Get payment request.
     * @return See: ${AuthorizationRequestDecoder.PAYMENT_REQUEST_NAME}
     */
    public PaymentRequest getPaymentRequest() {
        return paymentRequest;
    }

    private String[] paymentNetworks;
    /**
     * Get supported payment networks.
     * @return See: ${AuthorizationRequestDecoder.PAYMENT_NETWORKS_NAME}
     */
    public String[] getPaymentNetworks() {
        return paymentNetworks;
    }

    private String[] authzMethods;
    /**
     * Get supported authorization methods.
     * @return See: ${AuthorizationRequestDecoder.AUTHZ_METHODS_NAME}
     */
    public String[] getAuthzMethods() {
        return authzMethods;
    }

    private String optionalReceiptUrl;
    /**
     * Get optional receipt URL.
     * @return See: ${AuthorizationRequestDecoder.RECEIPT_URL_NAME}
     */
    public String getOptionalReceiptUrl() {
        return optionalReceiptUrl;
    }

    CBORMap cborMap;

    String[] arrayOfStrings(CBORInt label, int minusMax) {
        var cborArray = getArray(cborMap.get(label), minusMax);
        String stringArray[] = new String[cborArray.size()];
        for (int i = 0; i < cborArray.size(); i++) {
            stringArray[i] = getAnyString(cborArray.get(i));
        }
        return stringArray;
    }

    AuthorizationRequestDecoder() {}

    /**
     * Constructor.
     * @param authorizationRequest See: ${authorization-request}.
     */
    public AuthorizationRequestDecoder(CBORObject authorizationRequest) {
        CBORTag.COTX cotx = authorizationRequest.getTag().getCOTX();
        if (!cotx.id.equals(AUTHZ_REQUEST_ID)) {
            walletError(ERROR_UNEXPECTED_REQUEST_ID, cotx.id);
        }
        cborMap = cotx.getObject().getMap();
        paymentRequest = new PaymentRequest(cborMap.get(PAYMENT_REQUEST_LBL));
        paymentNetworks = arrayOfStrings(PAYMENT_NETWORKS_LBL, -MAX_SUPPORTED_NETWORKS);
        authzMethods = arrayOfStrings(AUTHZ_METHODS_LBL, -MAX_SUPPORTED_NETWORKS);
        optionalReceiptUrl = cborMap.containsKey(RECEIPT_URL_LBL) ?
            checkString(cborMap.get(RECEIPT_URL_LBL).getString(), URL_PATH_PATTERN) : null;
        authorizationRequest.checkForUnread();
    }

    //============================================================//
    //                  Documentation Support                     //
    //============================================================//

    static final String PAYMENT_REQUEST_NAME  = "paymentRequest";
    static final String PAYMENT_NETWORKS_NAME = "paymentNetworks";
    static final String AUTHZ_METHODS_NAME    = "authzMethods";
    static final String RECEIPT_URL_NAME      = "receiptUrl";

    @Override
    String getTableString() {
        return new Table()

            .add(PAYMENT_REQUEST_LBL, PAYMENT_REQUEST_NAME, Types.MAP,
                "${href.payment-request} is the core " +
                "<code class='entity'>Payee</code> request object.")

            .add(PAYMENT_NETWORKS_LBL, PAYMENT_NETWORKS_NAME, Types.ARRAY,
                "Non-empty list of payment network/method identifiers " +
                "that the <code class='entity'>Payee</code> supports. " +
                "Network identifiers are expressed as CBOR strings (<code>tstr</code>)." +
                "<div style='padding-top:0.5em'>" +
                "See also " +
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.PAYMENT_NETWORK_NAME) +
                " in the ${href.credential-database}.</div>")

            .add(AUTHZ_METHODS_LBL, AUTHZ_METHODS_NAME, Types.ARRAY,
                "Since protocols tend to evolve over time, the wallet provides support " +
                "for multiple versions through a non-empty list of accepted authorization " +
                "methods.  An authorization method consists of algorithms and process steps, " +
                "using the ${href.authorization-request} and the " +
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.AUTHZ_METHOD_NAME) +
                " of the selected credential as input data.")

            .add(RECEIPT_URL_LBL, RECEIPT_URL_NAME, Types.TSTR,
                "<i>Optional</i>: URL to a <code class='entity'>Payee</code> " +
                "receipt service." +
                "<div style='padding-top:0.5em'>See also ${href.receipts}.</div>")

            .getTableString();
    }

    @Override
    String getTitle() {
        return "Authorization Request";
    }

    @Override
    String getBeforeText() {
        return "An " + getTitle() + " consists of a CBOR <code>map</code> object, " +
            "embedded by a ${href.cotx} wrapper:" +
            "<div class='webpkifloat'><div style='padding:1em 2em'>" +
            "<code>1010([&quot;" + AUTHZ_REQUEST_ID + "&quot;,&nbsp;{<br></code>" +
            "<div style='padding:1em 0 1em 2em'><i>CBOR map...</i></div>" +
            "<code>}])</code>" +
            "</div></div>";
    }
 
    @Override
    String getAfterText() {
        return "The " + getTitle() + " represents the primary " +
            "<code class='entity'>Payee</code> to <code class='entity'>Wallet</code> message.";
    }
}

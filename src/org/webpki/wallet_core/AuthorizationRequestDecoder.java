package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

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

    private String[] supportedNetworks;
    /**
     * Get supported payment networks.
     * @return See: ${AuthorizationRequestDecoder.SUPPORTED_NETWORKS_NAME}
     */
    public String[] getSupportedNetworks() {
        return supportedNetworks;
    }

    private String optionalReceiptUrl;
    /**
     * Get optional receipt URL.
     * @return See: ${AuthorizationRequestDecoder.RECEIPT_URL_NAME}
     */
    public String getOptionalReceiptUrl() {
        return optionalReceiptUrl;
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
        CBORMap cborMap = cotx.getObject().getMap();
        paymentRequest = new PaymentRequest(cborMap.get(PAYMENT_REQUEST_LBL));
        var array = getArray(cborMap.get(SUPPORTED_NETWORKS_LBL), -MAX_SUPPORTED_NETWORKS);
        supportedNetworks = new String[array.size()];
        for (int i = 0; i < array.size(); i++) {
            supportedNetworks[i] = getAnyString(array.get(i));
        }
        optionalReceiptUrl = cborMap.containsKey(RECEIPT_URL_LBL) ?
            checkString(cborMap.get(RECEIPT_URL_LBL).getString(), URL_PATH_PATTERN) : null;
        authorizationRequest.checkForUnread();
    }

    //============================================================//
    //                  Documentation Support                     //
    //============================================================//

    static final String PAYMENT_REQUEST_NAME    = "paymentRequest";
    static final String SUPPORTED_NETWORKS_NAME = "supportedNetworks";
    static final String RECEIPT_URL_NAME        = "receiptUrl";

    @Override
    String getTableString() {
        return new Table()

            .add(PAYMENT_REQUEST_LBL, PAYMENT_REQUEST_NAME, Types.MAP,
                "${href.payment-request} is the core " +
                "<code class='entity'>Payee</code> request object.")

            .add(SUPPORTED_NETWORKS_LBL, SUPPORTED_NETWORKS_NAME, Types.ARRAY,
                "Non-empty list of payment network/method identifiers " +
                "that the <code class='entity'>Payee</code> supports. " +
                "Network identifiers are expressed as CBOR strings (<code>tstr</code>)." +
                "<div style='padding-top:0.5em'>" +
                "See also <kbd>" + ProviderInfo.NETWORK_ID_NAME + "</kbd> in the " +
                "${href.credential-database}.</div>")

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
            "<code>1010([&quot;" + MessageCommon.AUTHZ_REQUEST_ID + "&quot;,&nbsp;{<br></code>" +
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

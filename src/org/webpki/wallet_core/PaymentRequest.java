package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;

/**
 * The <code>PaymentRequest</code> class holds the transaction data of a request,
 */
public class PaymentRequest extends MapCommon {

    static final String AMOUNT_NAME             = "amount";
    static final String COMMON_NAME_NAME        = "commonName";
    static final String CURRENCY_NAME           = "currency";
    static final String REFERENCE_ID_NAME       = "referenceId";
    static final String NON_DIRECT_PAYMENT_NAME = "nonDirectPayment";

    private String commonName;
    /**
     * Get common name of the requester (merchant).
     * <p>
     * See: ${PaymentRequest.COMMON_NAME_NAME}.
     * </p>
     * @return Name string
     */
    public String getCommonName() {
        return commonName;
    }
 
    private String amount;
    /**
     * Get requested amount.
     * <p>
     * See: ${PaymentRequest.AMOUNT_NAME}.
     * </p>
     * @return Amount string
     */
    public String getAmount() {
        return amount;
    }

    private String currency;
    /**
     * Get requested currency.
     * <p>
     * See: ${PaymentRequest.CURRENCY_NAME}.
     * </p>
     * @return Currency string
     */
    public String getCurrency() {
        return currency;
    }

    private String referenceId;
    /**
     * Get requester reference ID.
     * <p>
     * See: ${PaymentRequest.REFERENCE_ID_NAME}.
     * </p>
     * @return Reference ID string
     */
    public String getReferenceId() {
        return referenceId;
    }

    private CBORTag nonDirectPayment;
    /**
     * Get requested non-direct payment option.
     * <p>
     * See: ${PaymentRequest.NON_DIRECT_PAYMENT_NAME}.
     * </p>
     * @return Non-direct option or <code>null</code>
     */
    public CBORTag getNonDirectPayment() {
        return nonDirectPayment;
    }

    PaymentRequest() {
        super(null);  // Only used for the document generator.
    }

    /**
     * Constructor.
     * @param commonName See: ${PaymentRequest.COMMON_NAME_NAME}
     * @param amount See: ${PaymentRequest.AMOUNT_NAME}
     * @param currency See: ${PaymentRequest.CURRENCY_NAME}
     * @param referenceId See: ${PaymentRequest.REFERENCE_ID_NAME}
     * @param nonDirectPayment See: ${PaymentRequest.NON_DIRECT_PAYMENT_NAME}
     */

    public PaymentRequest(String commonName,
                          String amount,
                          String currency,
                          String referenceId,
                          CBORObject nonDirectPayment) {
                              this(new CBORMap()
                                  .set(COMMON_NAME_LBL, new CBORString(commonName))
                                  .set(AMOUNT_LBL, new CBORString(amount))
                                  .set(CURRENCY_LBL, new CBORString(currency))
                                  .set(REFERENCE_ID_LBL, new CBORString(referenceId))
                                  .setDynamic((wr) -> nonDirectPayment == null ? 
                                      wr : wr.set(NON_DIRECT_PAYMENT_LBL, nonDirectPayment)));
    }

    PaymentRequest(CBORObject paymentRequest) {
        super(paymentRequest);
        commonName = getMapString(COMMON_NAME_LBL, COMMON_NAME_PATTERN);
        amount = getMapString(AMOUNT_LBL, AMOUNT_PATTERN);
        currency = getMapString(CURRENCY_LBL, CURRENCY_PATTERN);
        referenceId = getMapString(REFERENCE_ID_LBL, REFERENCE_ID_PATTERN);
        CBORObject ndp = mapObject.getConditionally(NON_DIRECT_PAYMENT_LBL, null);
        nonDirectPayment = ndp == null ? null : ndp.getTag();
    }

    @Override
    String getTableString() {
        return new Table()

            .add(COMMON_NAME_LBL, COMMON_NAME_NAME, Types.TSTR,
                "<code class='entity'>Payee</code> common name to be shown in the " +
                "${href.wallet-request-ui}" +
                "<div style='padding-top:0.5em'>" +
                "Note that common and <i>legal</i> names often differ.</div>")

            .add(AMOUNT_LBL, AMOUNT_NAME, Types.TSTR,
                "Monetary amount compatible with the regular expression: " +
                "<code style='white-space:nowrap'>^(0|[1-9][0-9]*)(\\.[0-9]+)?$</code>. " +
                "<div style='padding-top:0.5em'>" +
                "Amounts <b>must&nbsp;not</b> use more decimals than is " +
                "custom for prices for the specific <kbd>currency</kbd>.</div>")

            .add(CURRENCY_LBL, CURRENCY_NAME, Types.TSTR,
                "Currency expressed in the ${href.iso4217} <i>alphabetical</i> format." +
                "<div style='padding-top:0.5em'>See also the " + 
                CreateDocument.putAttribute(CredentialDatabase.class, 
                                            CredentialDatabase.CURRENCIES) +
                " attribute in the ${href.credential-database}.</div>")
    
            .add(REFERENCE_ID_LBL, REFERENCE_ID_NAME, Types.TSTR,
                "<code class='entity'>Payee</code> reference Id. " +
                "<div style='padding-top:0.5em'>" +
                "Reference Ids <b>must</b> be unique with respect to the " +
                "<code class='entity'>Payee</code>.</div>")

            .add(NON_DIRECT_PAYMENT_LBL, NON_DIRECT_PAYMENT_NAME, Types.COTX,
                "<i>Optional</i>: See also ${href.non-direct-payments-(ndp)}.")

           .getTableString();
    }

    @Override
    String getTitle() {
        return "Payment Request";
    }
}

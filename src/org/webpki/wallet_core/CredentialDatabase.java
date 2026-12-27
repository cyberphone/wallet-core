package org.webpki.wallet_core;

import org.webpki.cbor.CBORInt;

/**
 * The <code>Credential</code> class holds one credential database entry.
 */
public class CredentialDatabase extends TableExecutor {

    public static final String AUTHZ_METHOD_NAME     = "authzMethod";
    public static final CBORInt AUTHZ_METHOD_LBL     = new CBORInt(1);

    public static final String PAYMENT_NETWORK_NAME  = ProviderInfo.PAYMENT_NETWORK_NAME;
    public static final CBORInt PAYMENT_NETWORK_LBL  = new CBORInt(2);

    public static final String SERVICE_LOCATOR_NAME  = ProviderInfo.SERVICE_LOCATOR_NAME;
    public static final CBORInt SERVICE_LOCATOR_LBL  = new CBORInt(3);

    public static final String CURRENCIES_NAME       = "currencies";
    public static final CBORInt CURRENCIES_LBL       = new CBORInt(4);

    public static final String ACCOUNT_ID_NAME       = SignedAuthorization.ACCOUNT_ID_NAME;
    public static final CBORInt ACCOUNT_ID_LBL       = new CBORInt(5);

    public static final String SERIAL_NUMBER_NAME    = SignedAuthorization.SERIAL_NUMBER_NAME;
    public static final CBORInt SERIAL_NUMBER_LBL    = new CBORInt(6);

    public static final String ISSUED_NAME           = "issued";
    public static final CBORInt ISSUED_LBL           = new CBORInt(7);

    public static final String EXPIRES_NAME          = "expires";
    public static final CBORInt EXPIRES_LBL          = new CBORInt(8);

    public static final String CARD_IMAGE_NAME       = "cardImage";
    public static final CBORInt CARD_IMAGE_LBL       = new CBORInt(9);

    public static final String AUTHZ_KEY_HANDLE_NAME = "authzKeyHandle";
    public static final CBORInt AUTHZ_KEY_HANDLE_LBL = new CBORInt(10);

    public static final String AUTHZ_ALG_NAME        = "authzAlg";
    public static final CBORInt AUTHZ_ALG_LBL        = new CBORInt(11);

    public static final String AUTHZ_PUBLIC_KEY_NAME = "authzPublicKey";
    public static final CBORInt AUTHZ_PUBLIC_KEY_LBL = new CBORInt(12);

    public static final String AUTHZ_KEY_ID_NAME     = "authzKeyId";
    public static final CBORInt AUTHZ_KEY_ID_LBL     = new CBORInt(13);

    public static final String ENC_CONTENT_ALG_NAME  = "encContentAlg";
    public static final CBORInt ENC_CONTENT_ALG_LBL  = new CBORInt(14);

    public static final String ENC_KEY_ALG_NAME      = "encKeyAlg";
    public static final CBORInt ENC_KEY_ALG_LBL      = new CBORInt(15);

    public static final String ENC_PUBLIC_KEY_NAME   = "encPublicKey";
    public static final CBORInt ENC_PUBLIC_KEY_LBL   = new CBORInt(16);

    public static final String ENC_KEY_ID_NAME       = "encKeyId";
    public static final CBORInt ENC_KEY_ID_LBL       = new CBORInt(17);

    public static final String ENC_RENEW_URL_NAME    = "encRenewUrl";
    public static final CBORInt ENC_RENEW_URL_LBL    = new CBORInt(18);

    CredentialDatabase() {}

    @Override
    String getTableString() {
        return new Table()

            .add(AUTHZ_METHOD_LBL, AUTHZ_METHOD_NAME, Types.TSTR,
                "<code style='white-space:nowrap'>&quot;" + WalletConstants.AUTHZ_RESPONSE_ID + "&quot;</code>.")

            .add(PAYMENT_NETWORK_LBL, PAYMENT_NETWORK_NAME, Types.TSTR,
                "Payment network/method identifier. " +
                "Since payment networks are likely to continue having unique message " +
                "solutions, the <code class='entity'>Payee</code> needs to " +
                "identify the specific network before making a transaction request." +
                "<div style='padding-top:0.5em'>" +
                "Payment network identifiers may be expressed as URLs or as " +
                "simple names like \"VISA\".  Note that this concept does not " +
                "make a distinction between payment methods or \"schemes\".</div>" +
                "<div style='padding-top:0.5em'>See also ${href.provider-info}.</div>")

            .add(SERVICE_LOCATOR_LBL, SERVICE_LOCATOR_NAME, Types.TSTR,
                "The <kbd>" + ProviderInfo.SERVICE_LOCATOR_NAME + 
                "</kbd> attribute enables the <code class='entity'>Payee</code> " +
                "to find the end-point of the specific payment service (like a bank), " +
                "associated with the payment credential." +
                "<div style='padding-top:0.5em'>" +
                "The <kbd>" + ProviderInfo.SERVICE_LOCATOR_NAME + 
                "</kbd> method to use is dictated by the <kbd>" +
                ProviderInfo.PAYMENT_NETWORK_NAME + "</kbd> identifier. Currently the following " +
                "locator methods are envisioned:<ul>" +
                "<li><i>Card Network</i>: <code>PAN</code> containing a <code>BIN</code> while the " +
                "account number is always zero like <code>XXXXXX000000000C</code></li>" +
                "<li><i>Direct URL</i>: <code>https://pay.mybank.com/authz</code><br>" +
                "Not recommended for large-scale deployments.</li>" + 
                "<li><i>Host Name</i>: <code>mybank.com</code><br>This method builds on the " +
                "<code style='white-space:nowrap'>&quot;/.well-known/&quot;</code> " +
                "[${href.rfc8615}] URL extension.  Tentative path-name: " +
                "<code style='white-space:nowrap'>&quot;saturn-wallet&quot;</code>. Note that this method may cause " +
                "a redirect (<code style='white-space:nowrap'>HTTP 302</code>) as well.</li>" +
                "<li><i>Lookup Service</i>: This method builds on the " +
                "<code style='white-space:nowrap'>&quot;/.well-known/&quot;</code> " +
                "[${href.rfc8615}] URL extension.  Unlike the <i>Host&nbsp;Name</i> solution, " +
                "this method returns an entry in a service database (T.B.D.). " +
                "Tentative path-name: " +
                "<code style='white-space:nowrap'>&quot;saturn-lookup&quot;</code>. " +
                "Note that this method may cause " +
                "a redirect (<code style='white-space:nowrap'>HTTP 302</code>) as well.</li></ul>")

            .add(CURRENCIES_LBL, CURRENCIES_NAME, Types.ARRAY,
                "Non-empty list of supported currencies expressed in the ${href.iso4217} " +
                "<i>alphabetical</i> format." +
                "<div style='padding-top:0.5em'>If the " +
                CreateDocument.putAttribute(PaymentRequest.class,
                                            PaymentRequest.CURRENCY_NAME) +
                " element of the ${href.payment-request} " +
                "does not match any of the listed <kbd>currencies</kbd> of the " +
                "selected payment credential, the <code class='entity'>Wallet</code> UI " +
                "should inform the <code class='entity'>Payer</code> that " +
                "currency conversion fees may apply.</div>")

            .add(ACCOUNT_ID_LBL, ACCOUNT_ID_NAME, Types.TSTR,
                "Account identifier associated with the payment credential." +
                "<div style='padding-top:0.5em'>See also ${href.signed-authorization}.</div>")

            .add(SERIAL_NUMBER_LBL, SERIAL_NUMBER_NAME, Types.TSTR,
                "Serial number of the payment credential." +
                "<div style='padding-top:0.5em'>See also ${href.signed-authorization}.</div>")

            .add(ISSUED_LBL, ISSUED_NAME, Types.TSTR,
                "Issued date/time in ISO UTC notation like " +
                "<code style='white-space:nowrap'>2026-12-05T00:00:00Z</code>.")
        
            .add(EXPIRES_LBL, EXPIRES_NAME, Types.TSTR,
                "Expired date/time in ISO UTC notation like " +
                "<code style='white-space:nowrap'>2030-12-05T00:00:00Z</code>.")

            .add(CARD_IMAGE_LBL, CARD_IMAGE_NAME, Types.BSTR,
                "Card image associated with the payment credential. " +
                "Card images are used for aiding " +
                "<code class='entity'>Payer</code> administration of " +
                "payment credentials as well " +
                "as being featured in the ${href.wallet-request-ui}. " +
                "<div style='padding-top:0.5em'>" +
                "Card images <b>must</b> be in ${href.svg} format and tentatively having " +
                "a size of <code>300&times;180</code> pixels.</div>")

            .add(AUTHZ_ALG_LBL, AUTHZ_ALG_NAME, Types.INT32,
                "COSE signature algorithm that <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(SignatureContainer.class,
                                            SignatureContainer.ALGORITHM_NAME) + 
                " attribute of the ${href.signature-container}")

            .add(AUTHZ_KEY_HANDLE_LBL, AUTHZ_KEY_HANDLE_NAME, Types.ANY,
                "Local handle to the private key to use for creating the " +
                CreateDocument.putAttribute(SignatureContainer.class,
                                            SignatureContainer.SIGNATURE_VALUE_NAME) + 
                " attribute of the ${href.signature-container} object.")

            .add(AUTHZ_PUBLIC_KEY_LBL, AUTHZ_PUBLIC_KEY_NAME, Types.ANY,
                "Authorization public key." +
                "<div style='padding-top:0.5em'>" +
                "Note that if the <kbd>" + AUTHZ_KEY_ID_NAME + 
                "</kbd> attribute is <i>undefined</i>, " +
                "the <kbd>" + AUTHZ_PUBLIC_KEY_NAME +
                "</kbd> attribute <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(SignatureContainer.class,
                                            SignatureContainer.PUBLIC_KEY_NAME) +
                " attribute of the ${href.signature-container} object.</div>")
            
            .add(AUTHZ_KEY_ID_LBL, AUTHZ_KEY_ID_NAME, Types.INT32,
                "<i>Optional</i>: If the <kbd>" +
                AUTHZ_KEY_ID_NAME +
                "</kbd> attribute is <i>defined</i>, it <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(SignatureContainer.class,
                                            SignatureContainer.KEY_ID_NAME) + 
                " attribute of the ${href.signature-container} object, " +
                "instead of <kbd>" + AUTHZ_PUBLIC_KEY_NAME + "</kbd>.")

            .add(ENC_CONTENT_ALG_LBL, ENC_CONTENT_ALG_NAME, Types.INT32,
                "COSE content encryption algorithm that <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(AuthorizationResponseDecoder.class,
                                            AuthorizationResponseDecoder.ALGORITHM_NAME) +
                " attribute of the ${href.authorization-response} object.")

            .add(ENC_KEY_ALG_LBL, ENC_KEY_ALG_NAME, Types.INT32,
                "COSE key encryption algorithm that <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(KeyEncryption.class,
                                            KeyEncryption.ALGORITHM_NAME) +
                " attribute of the ${href.key-encryption} object.")

            .add(ENC_PUBLIC_KEY_LBL, ENC_PUBLIC_KEY_NAME, Types.ANY,
                "<code class='entity'>Issuer</code> encryption public key to use " +
                "for creating ${href.authorization-response} objects." +
                "<div style='padding-top:0.5em'>" +
                "To avoid becoming &quot;super-cookies&quot;, <kbd>" +
                ENC_PUBLIC_KEY_NAME + "</kbd> objects <b>must</b> be <i>shared</i> " +
                "by multiple clients.</div>" +
                "<div style='padding-top:0.5em'>" +
                "Note that if the <kbd>" + ENC_KEY_ID_NAME + 
                "</kbd> attribute is <i>undefined</i>, " +
                "the <kbd>" + ENC_PUBLIC_KEY_NAME +
                "</kbd> attribute <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(KeyEncryption.class,
                                            KeyEncryption.PUBLIC_KEY_NAME) +
                " attribute of the ${href.key-encryption} object.</div>")
            
            .add(ENC_KEY_ID_LBL, ENC_KEY_ID_NAME, Types.ANY,
                "<i>Optional</i>: If the <kbd>" +
                ENC_KEY_ID_NAME +
                "</kbd> attribute is <i>defined</i>, it <b>must</b> be assigned to the " +
                CreateDocument.putAttribute(KeyEncryption.class,
                                            KeyEncryption.KEY_ID_NAME) + 
                " attribute of the ${href.key-encryption} object, instead of <kbd>" +
                ENC_PUBLIC_KEY_NAME + "</kbd>.")
 
            .add(ENC_RENEW_URL_LBL, ENC_RENEW_URL_NAME, Types.TSTR,
                "URL to a Web service providing a CBOR array with the most recent " +
                "<code class='entity'>Issuer</code> encryption <i>public</i> keys in " +
                "${href.cose} format, where at least one of the keys are supposed to be " +
                "compatible with the current wallet software." +
                "<div style='padding-top:0.5em'>The purpose of the renewal URL is to " +
                "maintain &quot;freshness&quot; of the <kbd>" + ENC_PUBLIC_KEY_NAME + 
                "</kbd> attribute. The <kbd>" + ENC_RENEW_URL_NAME + "</kbd> URL " +
                "should preferably be polled at least once per month.</div>" +
                "<div style='padding-top:0.5em'>If the found key contains a " +
                "<code>kid</code> <code>(COSE 2)</code>, the argument <b>must</b> " +
                "be assigned to the <kbd>" + ENC_KEY_ID_NAME + "</kbd> attribute, " +
                "else <kbd>" + ENC_KEY_ID_NAME + "</kbd> <b>must</b> be <i>removed</i>.</div>" +
                "<div style='padding-top:0.5em'>Keys should be ordered in " +
                "descending preference order.</div>" )

            .getTableString();
    }

    @Override
    String getBeforeText() {
        return 
            "A fundamental part of the <code class='entity'>Wallet</code> is a " +
            "local database holding enrolled payment credentials. " +
            "Each authorization method is associated with a specific " +
            "set of elements, identified by the <i>mandatory</i> " +
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.AUTHZ_METHOD_NAME) + 
            " element." +
            "<div style='padding-top:0.5em'>The following definitions represent " +
            "the elements associated with the <code style='white-space:nowrap'>&quot;" + 
            WalletConstants.AUTHZ_RESPONSE_ID +
            "&quot;</code> authorization method:</div>";      
    }

    @Override
    String getAfterText() {
        return """
Note that although credential data types listed here are 
expressed as CBOR, the actual representation is platform-dependent""";     
    }

    @Override
    String getTitle() {
        return "Credential Database";
    }
}

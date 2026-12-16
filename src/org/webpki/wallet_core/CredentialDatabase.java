package org.webpki.wallet_core;

/**
 * The <code>Credential</code> class holds one credential database entry.
 */
public class CredentialDatabase extends TableExecutor {

    public static final String AUTHZ_METHOD_NAME      = "authzMethod";
    public static final String CURRENCIES             = "currencies";
    public static final String ISSUED_NAME            = "issued";
    public static final String EXPIRES_NAME           = "expires";
    public static final String CARD_IMAGE_NAME        = "cardImage";
    public static final String AUTHZ_KEY_HANDLE_NAME  = "authzKeyHandle";
    public static final String AUTHZ_ALG_NAME         = "authzAlg";
    public static final String AUTHZ_PUBLIC_KEY_NAME  = "authzPublicKey";
    public static final String AUTHZ_KEY_ID_NAME      = "authzKeyId";
    public static final String ENC_CONTENT_ALG_NAME   = "encContentAlg";
    public static final String ENC_KEY_ALG_NAME       = "encKeyAlg";
    public static final String ENC_PUBLIC_KEY_NAME    = "encPublicKey";
    public static final String ENC_KEY_ID_NAME        = "encKeyId";

    CredentialDatabase() {}

    StringBuilder table = new StringBuilder("<div class='webpkifloat'>" +
             "<table class='webpkitable' style='width:52em'>" +
                "<tr><th>Name</th><th>Type</th>" +
                    "<th style='width:100%'>Description</th></tr>");

    void add(String name, Types type, String description) {
        table.append("<tr id='")
             .append(getPrefix())
             .append(name.toLowerCase())
             .append("'><td><kbd>")
             .append(name)
             .append("</kbd></td><td style='text-align:center'><code>")
             .append(type.getHTML())
             .append("</code></td><td>")
             .append(description)
             .append("</td></tr>\n");
    }

    @Override
    String getTableString() {

        add(AUTHZ_METHOD_NAME, Types.TSTR,
            "Each credential is associated with a specific ${href.authorization-response} object " +
            "and method.  This specification covers: " +
            "<code style='white-space:nowrap'>" + MessageCommon.AUTHZ_RESPONSE_ID + "</code>.");

        add(CURRENCIES, Types.ARRAY,
            "Non-empty list of supported currencies expressed in the ${href.iso4217} " +
            "<i>alphabetical</i> format. " +
            "In the case the " +
            CreateDocument.putAttribute(PaymentRequest.class,
                                        PaymentRequest.CURRENCY_NAME) +
            " element of the ${href.payment-request} " +
            "does not match any of the listed <kbd>currencies</kbd> of the " +
            "selected payment credential, the <code class='entity'>Wallet</code> UI " +
            "should inform the <code class='entity'>Payer</code> that " +
            "currency conversion fees may apply.");

        add(ProviderInfo.NETWORK_ID_NAME, Types.TSTR,
            "Payment network/method identifier. " +
            "Since payment networks are likely to continue having unique message " +
            "solutions, the <code class='entity'>Payee</code> needs to " +
            "identify the specific network before making a transaction request." +
            "<div style='padding-top:0.5em'>" +
            "Payment network identifiers may be expressed as URLs or as " +
            "simple names like \"VISA\".  Note that this concept does not " +
            "make a distinction between payment methods or \"schemes\".</div>" +
            "<div style='padding-top:0.5em'>See also ${href.provider-info}.</div>");

        add(ProviderInfo.SERVICE_LOCATOR_NAME, Types.TSTR,
            "Payment service URL or host name. " +
            "This attribute enables the <code class='entity'>Payee</code> " +
            "to find the end-point of the specific payment service (like a bank), " +
            "associated with the payment credential." +
            "<div style='padding-top:0.5em'>" +
            "How to interpret this attribute is dictated by the <kbd>" +
            ProviderInfo.NETWORK_ID_NAME + "</kbd> identifier. If <kbd>" + 
            ProviderInfo.SERVICE_LOCATOR_NAME + "</kbd> is expressed as a host-name only, " +
            "a <code style='white-space:nowrap'>&quot;/.well-known/&quot;</code> " +
            "[${href.rfc8615}] URL extension would preferably be used.</div>");

        add(SignedAuthorization.ACCOUNT_ID_NAME, Types.TSTR,
            "Account identifier associated with the payment credential." +
            "<div style='padding-top:0.5em'>See also ${href.signed-authorization}.</div>");

        add(SignedAuthorization.SERIAL_NUMBER_NAME, Types.TSTR,
            "Serial number of the payment credential." +
            "<div style='padding-top:0.5em'>See also ${href.signed-authorization}.</div>");

        add(ISSUED_NAME, Types.TSTR,
            "Issued date/time in ISO UTC notation like " +
            "<code style='white-space:nowrap'>2026-12-05T00:00:00Z</code>.");
    
        add(EXPIRES_NAME, Types.TSTR,
            "Expired date/time in ISO UTC notation like " +
            "<code style='white-space:nowrap'>2030-12-05T00:00:00Z</code>.");

        add(CARD_IMAGE_NAME, Types.BSTR,
            "Card image associated with the payment credential. " +
            "Card images are used for aiding " +
            "<code class='entity'>Payer</code> administration of " +
            "payment credentials as well " +
            "as being featured in the ${href.wallet-request-ui}. " +
            "<div style='padding-top:0.5em'>" +
            "Card images <b>must</b> be in ${href.svg} format and tentatively having " +
            "a size of <code>300&times;180</code> pixels.</div>");

        add(AUTHZ_ALG_NAME, Types.INT32,
            "COSE signature algorithm that <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(SignatureContainer.class,
                                        SignatureContainer.ALGORITHM_NAME) + 
            " attribute of the ${href.signature-container}");

        add(AUTHZ_KEY_HANDLE_NAME, Types.PS,
            "Local handle to the private key to use for creating the " +
            CreateDocument.putAttribute(SignatureContainer.class,
                                        SignatureContainer.SIGNATURE_VALUE_NAME) + 
            " attribute of the ${href.signature-container} object.");

        add(AUTHZ_PUBLIC_KEY_NAME, Types.PS,
            "Authorization public key." +
            "<div style='padding-top:0.5em'>" +
            "Note that if the <kbd>" + AUTHZ_KEY_ID_NAME + 
            "</kbd> attribute is <i>undefined</i>, " +
            "the <kbd>" + AUTHZ_PUBLIC_KEY_NAME +
            "</kbd> attribute <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(SignatureContainer.class,
                                        SignatureContainer.PUBLIC_KEY_NAME) +
            " attribute of the ${href.signature-container} object.</div>");
        
        add(AUTHZ_KEY_ID_NAME, Types.INT32,
            "<i>Optional</i>: If the <kbd>" +
            AUTHZ_KEY_ID_NAME +
            "</kbd> attribute is <i>defined</i>, it <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(SignatureContainer.class,
                                        SignatureContainer.KEY_ID_NAME) + 
            " attribute of the ${href.signature-container} object, " +
            "instead of <kbd>" + AUTHZ_PUBLIC_KEY_NAME + "</kbd>.");

        add(ENC_CONTENT_ALG_NAME, Types.INT32,
            "COSE content encryption algorithm that <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(AuthorizationResponseDecoder.class,
                                        AuthorizationResponseDecoder.ALGORITHM_NAME) +
            " attribute of the ${href.authorization-response} object.");

        add(ENC_KEY_ALG_NAME, Types.INT32,
            "COSE key encryption algorithm that <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(KeyEncryption.class,
                                        KeyEncryption.ALGORITHM_NAME) +
            " attribute of the ${href.key-encryption} object.");

        add(ENC_PUBLIC_KEY_NAME, Types.PS,
            "Encryption public key to use for creating " +
            "${href.authorization-response} objects." +
            "<div style='padding-top:0.5em'>" +
            "Note that <kbd>" + ENC_PUBLIC_KEY_NAME +
            "</kbd> objects are provided by credential issuers. " +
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
            " attribute of the ${href.key-encryption} object.</div>");
        
        add(ENC_KEY_ID_NAME, Types.ANY,
            "<i>Optional</i>: If the <kbd>" +
            ENC_KEY_ID_NAME +
            "</kbd> attribute is <i>defined</i>, it <b>must</b> be assigned to the " +
            CreateDocument.putAttribute(KeyEncryption.class,
                                        KeyEncryption.KEY_ID_NAME) + 
            " attribute of the ${href.key-encryption} object, instead of <kbd>" +
            ENC_PUBLIC_KEY_NAME + "</kbd>.");
 
        return table.append("</table></div>").toString();
    }

    @Override
    String getBeforeText() {
        return """
A fundamental part of the <code class='entity'>Wallet</code> is a local database holding
enrolled payment credentials.
Note that although credential data types listed here are mainly expressed as CBOR,
other representations may be used.
The only requirement is that credential data types can be securely
mapped back and forth to CBOR.
<p>
The data type <code>&quot;ps&quot;</code> denotes a platform-specific solution.
</p>
<p style='margin-bottom:0.5em;padding-bottom:0'>
Each entry in the database contains a payment credential according
to the following definition:
</p>""";        
    }

    @Override
    String getTitle() {
        return "Credential Database";
    }
}

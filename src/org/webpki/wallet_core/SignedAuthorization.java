package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORCryptoConstants;

/**
 * The <code>SignedAuthorization</code> class is only used for documentation purposes.
 * See {@link AuthorizationResponseDecoder#getSignedAuthorization()} and
 * {@link AuthorizationResponseEncoder#getSignedAuthorization()}.
 */
class SignedAuthorization extends TableExecutor {

    static final String UNENCRYPTED_DATA_NAME    = "unencryptedData";
    static final String RESPONSE_ENCRYPTION_NAME = "responseEncryption";
    static final String ACCOUNT_ID_NAME          = "accountId";
    static final String SERIAL_NUMBER_NAME       = "serialNumber";
    static final String TIME_STAMP_NAME          = "timeStamp";
    static final String DEVICE_DATA_NAME         = "deviceData";
    static final String PLATFORM_DATA_NAME       = "platformData";
    static final String WALLET_DATA_NAME         = "walletData";
    static final String LOCATION_NAME            = "location";
    static final String AUTHZ_SIGNATURE_NAME     = "authzSignature";
 
    SignedAuthorization() {}

    @Override
    String getTableString() {
        return new Table()

            .add(UNENCRYPTED_DATA_LBL, UNENCRYPTED_DATA_NAME, Types.MAP,
                "Holds the ${href.unencrypted-data} object.")

            .add(RESPONSE_ENCRYPTION_LBL, RESPONSE_ENCRYPTION_NAME, Types.MAP,
                "Holds the ${href.response-encryption} object.")

            .add(ACCOUNT_ID_LBL, ACCOUNT_ID_NAME, Types.TSTR,
                CreateDocument.copyCredentialDatabaseAttribute(ACCOUNT_ID_NAME))

            .add(SERIAL_NUMBER_LBL, SERIAL_NUMBER_NAME, Types.TSTR,
                CreateDocument.copyCredentialDatabaseAttribute(SERIAL_NUMBER_NAME))

            .add(TIME_STAMP_LBL, TIME_STAMP_NAME, Types.TSTR,
                "ISO date-time string according to [${href.rfc3339}] " +
                "using UTC (Z) or local time (with UTC offset <code>&#xb1;hh:mm</code>)." +
                "<div style='padding-top:0.5em'>" +
                "The purpose of the <kbd>" + TIME_STAMP_NAME + "</kbd> attribute is to provide " +
                "a means for an <code class='entity'>Issuer</code> to verify " +
                "the &quot;freshness&quot; of a received ${href.authorization-response}. " +
                "The recommended method is using a cache holding a hash of the " +
                "associated ${href.signed-authorization} " +
                "and its <kbd>" + TIME_STAMP_NAME + "</kbd>, " +
                "where the latter is used to automatically remove a cache entry when the " +
                "authorization is considered to be expired. " +
                "This arrangement is either used for protection against replay, " +
                "or for supporting <i>idempotent</i> operation.</div>" +
                "<div style='padding-top:0.5em'>" +
                "Note that authorizations that already have expired or are too new <b>must</b> " +
                "be rejected.</div>" +
                "<div style='padding-top:0.5em'>" +
                "<i>Tentative</i> lower limit:<br>" +
                "<kbd>" + TIME_STAMP_NAME + "</kbd><code> &gt; currentTime - 600s</code><br>" +
                "</div><div style='padding-top:0.5em'>" +
                "<i>Tentative</i> higher limit:<br>" +
                "<kbd>" + TIME_STAMP_NAME + "</kbd><code> &lt; currentTime + 60s</code></div>")

            .add(DEVICE_DATA_LBL, DEVICE_DATA_NAME, Types.ARRAY,
                "Array holding the name and version of the hardware device " +
                "in <code>[0]</code> and <code>[1]</code> respectively, expressed as " +
                "CBOR strings (<code>tstr</code>).")

            .add(PLATFORM_DATA_LBL, PLATFORM_DATA_NAME, Types.ARRAY,
                "Array holding the name and version of the operating system in " +
                "<code>[0]</code> and <code>[1]</code> respectively, expressed as " +
                "CBOR strings (<code>tstr</code>).")

            .add(WALLET_DATA_LBL, WALLET_DATA_NAME, Types.ARRAY,
                "Array holding the name and version of the <code class='entity'>Wallet</code> " +
                "software in <code>[0]</code> and <code>[1]</code> respectively, expressed as " +
                "CBOR strings (<code>tstr</code>).")

            .add(LOCATION_LBL, LOCATION_NAME, Types.ARRAY,
                "<i>Optional</i>: Array holding the current latitude <code>[0]</code> " +
                "and longitude <code>[1]</code> of the <code class='entity'>Wallet</code> " +
                "device, expressed as CBOR floating point values." +
                "<div style='padding-top:0.5em'>" +
                "This option depends on <code class='entity'>Payer</code> " +
                "privacy settings.</div>")

            .add(CBORCryptoConstants.CSF_CONTAINER_LBL, AUTHZ_SIGNATURE_NAME, Types.MAP,
                "Holds a CSF ${href.signature-container} object.")
    
            .getTableString();
    }

    @Override
    String getTitle() {
        return "Signed Authorization";
    }


    @Override
    String getBeforeText() {
        return "A " + getTitle() + " consists of a CBOR <code>map</code> with the following labels:";
    }

    @Override
    String getAfterText() {
        return "For an example, see ${href.signature-validation}.";
    }
}

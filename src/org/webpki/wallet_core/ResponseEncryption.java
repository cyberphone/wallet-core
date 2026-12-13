package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORBytes;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

import org.webpki.crypto.ContentEncryptionAlgorithms;

/**
 * The <code>ResponseEncryption</code> class holds the response encryption parameters.
 */
public class ResponseEncryption extends MapCommon {

    static final String ALGORITHM_NAME    = SignatureContainer.ALGORITHM_NAME;
    static final String INSTANCE_KEY_NAME = "instanceKey";

    ResponseEncryption() {
        super(null);  // Only used for the document generator.
    }

    private byte[] instanceKey;
    /**
     * Get encryption key.
     * @return Symmetric key.
     */
    public byte[] getInstanceKey() {
        return instanceKey;
    }

    private ContentEncryptionAlgorithms algorithm;
    /**
     * Get encryption algorithm.
     * @return Encryption algorithm.
     */
    public ContentEncryptionAlgorithms getAlgorithm() {
        return algorithm;
    }

    ResponseEncryption(CBORObject responseEncryption) {
        super(responseEncryption);
        algorithm = ContentEncryptionAlgorithms.getAlgorithmFromId(getObject(
            ALGORITHM_LBL).getInt32());
        instanceKey = getObject(INSTANCE_KEY_LBL).getBytes();
        if (algorithm.getKeyLength() != instanceKey.length) {
            walletError(ERROR_ALG_VERSUS_KEY_LENGTH);
        }
    }

    /**
     * Constructor.
     * @param algorithm See: ${response-encryption}.
     * @param instanceKey ${response-encryption}.
     */
    public ResponseEncryption(ContentEncryptionAlgorithms algorithm, byte[] instanceKey) {
        this(new CBORMap()
            .set(ALGORITHM_LBL, new CBORInt(algorithm.getCoseAlgorithmId()))
            .set(INSTANCE_KEY_LBL, new CBORBytes(instanceKey)));
    }

    @Override
    String getTableString() {
        return new Table()
            .add(ALGORITHM_LBL, ALGORITHM_NAME, Types.INT32,
                "Copy of the " +
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.ENC_CONTENT_ALG_NAME) +
                " attribute of the selected payment credential in the " +
                "${href.credential-database}.")

            .add(INSTANCE_KEY_LBL, INSTANCE_KEY_NAME, Types.BSTR,
                "Random encryption key, initialized for each " +
                "authorization request." +
                "<div style='padding-top:0.5em'>" +
                "The length of the <kbd>" + INSTANCE_KEY_NAME + 
                "</kbd> attribute <b>must</b> match the <kbd>" + ALGORITHM_NAME + "</kbd>.</div>")

            .getTableString();
    }

    @Override
    String getTitle() {
        return "Response Encryption";
    }

    @Override
    String getBeforeText() {
        return 
            "The " + getTitle() + " object provides a means for an " +
            "<code class='entity'>Issuer</code> to return " +
            "messages to the <code class='entity'>Payer</code> " +
            "like &quot;Out&nbsp;of&nbsp;funds&quot; through " +
            "the regular transaction channel, and that " +
            "without revealing any personal information to intermediaries. " +
            "In addition, " + getTitle()  + " also serves as a strong <i>nonce</i>, " +
            "ensuring that ${href.signed-authorization} objects become unique, irrespective " +
            "of ${href.authorization-request} data and time-stamps." +
            "<div style='padding-top:0.5em'>" +
            "This concept can also be used to force the <code class='entity'>Payer</code> " +
            "to provide additional information which could be needed for high-value " +
            "or &quot;suspicious&quot; transaction requests.</div>";
    }

    static final String ERROR_ALG_VERSUS_KEY_LENGTH =
        "Key length and algorithm are incompatible";
}

package org.webpki.wallet_core;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.OffsetDateTime;

import java.util.EnumSet;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyEncrypter;
import org.webpki.cbor.CBORAsymKeySigner;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORBytes;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORDecoder;
import org.webpki.cbor.CBORFloat;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;
import org.webpki.cbor.CBORUtil;

import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.CryptoException;
import org.webpki.crypto.KeyEncryptionAlgorithms;

public class AuthorizationResponseDecoder {

    public static interface LogSignedData {
        public void signedData(CBORObject cborObject);
    }

    private LogSignedData logSignedData;

    private UnencryptedData unencryptedData;

    private String accountId;
    private String serialNumber;

    private PrivateKey authzPrivateKey;
    private PublicKey authzPublicKey;

    private PublicKey encPublicKey;
    private ContentEncryptionAlgorithms encContentAlg;
    private KeyEncryptionAlgorithms encKeyAlg;
    private CBORObject encKeyId;

    private OffsetDateTime timeStamp;

    private String platform;
    private String platformVersion;

    private String wallet;
    private String walletVersion;

    private byte[] instanceKey;

    private CBORArray location;

    private CBORAsymKeyValidator.KeyLocator signatureKeyLocator;

    private CBORAsymKeyDecrypter.KeyLocator encryptionKeyLocator;

    public AuthorizationResponseDecoder() {
    }

    public AuthorizationResponseDecoder
        setSignatureKeyLocator(CBORAsymKeyValidator.KeyLocator signatureKeyLocator) {
            this.signatureKeyLocator = signatureKeyLocator;
        return this;
    }

    public AuthorizationResponseDecoder
        setEncryptionKeyLocator(CBORAsymKeyDecrypter.KeyLocator encryptionKeyLocator) {
            this.encryptionKeyLocator = encryptionKeyLocator;
        return this;
    }

    public AuthorizationResponseDecoder setLogSignedData(LogSignedData logSignedData) {
        this.logSignedData = logSignedData;
        return this;
    }

    public CBORMap decode(CBORObject authorizationResponse) {
        CBORMap decryptedData = CBORDecoder.decode(new CBORAsymKeyDecrypter(encryptionKeyLocator)
            .setTagPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject object) {
                String id = object.getTag().getCOTX().id;
                if (!id.equals(AUTHZ_RESPONSE_ID)) {
                    walletError("Unknown authzObjectId: %s", id);
                }
            }
    
        }).setCustomDataPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject customData) {
                unencryptedData = new UnencryptedData(customData);
            }
                                
        }).decrypt(authorizationResponse)).getMap();

        // Reassemble SignedAuthorization
        CBORMap signedAuthorization = new CBORMap().set(UNENCRYPTED_DATA_LBL, 
                unencryptedData.mapObject).merge(decryptedData);
        return signedAuthorization;
    }

}

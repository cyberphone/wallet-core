package org.webpki.wallet_core;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.OffsetDateTime;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORAsymKeyEncrypter;
import org.webpki.cbor.CBORAsymKeySigner;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORTag;
import org.webpki.cbor.CBORUtil;

import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

public class AuthorizationResponseEncoder {

    public interface LogSignedData {
        public void signedData(CBORObject cborObject);
    }

    private CBORMap map;

    private LogSignedData logSignedData;

    private UnencryptedData unencryptedData;

    private PrivateKey authzPrivateKey;
    private PublicKey authzPublicKey;

    private PublicKey encPublicKey;
    private ContentEncryptionAlgorithms encContentAlg;
    private KeyEncryptionAlgorithms encKeyAlg;
    private CBORObject encKeyId;

    private OffsetDateTime timeStamp;


    public AuthorizationResponseEncoder() {
        map = new CBORMap();
    }

    public AuthorizationResponseEncoder setUnencryptedData(UnencryptedData unencryptedData) {
        this.unencryptedData = unencryptedData;
        return this;
    }

    public AuthorizationResponseEncoder setSignatureParameters(PrivateKey authzPrivateKey, 
                                                               PublicKey authzPublicKey) {
        this.authzPrivateKey = authzPrivateKey;
        this.authzPublicKey = authzPublicKey;
        return this;
    }

    public AuthorizationResponseEncoder
        setEncryptionParameters(PublicKey encPublicKey,
                                ContentEncryptionAlgorithms encContentAlg,
                                KeyEncryptionAlgorithms encKeyAlg,
                                CBORObject encKeyId) {
        if (encKeyAlg.isRsa()) {
            walletError("RSA algorithms are not supported");
        }
        this.encPublicKey = encPublicKey;
        this.encContentAlg = encContentAlg;
        this.encKeyAlg = encKeyAlg;
        this.encKeyId = encKeyId;
        return this;
    }

    public AuthorizationResponseEncoder setTimeStamp(OffsetDateTime timeStamp) {
        this.timeStamp = timeStamp;
        return this;
    }

    public AuthorizationResponseEncoder setLogSignedData(LogSignedData logSignedData) {
        this.logSignedData = logSignedData;
        return this;
    }

    public byte[] encode() {
        CBORObject authorizationResponse = new CBORAsymKeySigner(authzPrivateKey)
            .setPublicKey(authzPublicKey)
            .sign(new CBORTag(AUTHZ_RESPONSE_SIG_ID, map
                .set(UNENCRYPTED_DATA_LBL, unencryptedData.mapObject)
                .set(TIME_STAMP_LBL, 
                    CBORUtil.createDateTime(timeStamp == null ?
                                        OffsetDateTime.now() : timeStamp, false, false))));
        /* 
            .set(RESPONSE_ENCRYPTION_LBL, responseEncryption)
            .set(ACCOUNT_ID_LBL, new CBORString(PAYER_ACCOUNT))
            .set(SERIAL_NUMBER_LBL, new CBORString(SERIAL_NUMBER))
            .set(TIME_STAMP_LBL, new CBORString(TIME_STAMP))
            .set(PLATFORM_DATA_LBL, platformData)
            .set(LOCATION_LBL, location)
            .set(WALLET_DATA_LBL, walletData)));
        */

        // For debug purposes we need data in clear.
        if (logSignedData != null) {
            logSignedData.signedData(authorizationResponse);
        }

        // Remove UnencryptedData from the object that is to be encrypted.
        map.remove(UNENCRYPTED_DATA_LBL);

        // Encrypt and create the final resuly.
        return new CBORAsymKeyEncrypter(encPublicKey, 
                                        encKeyAlg,
                                        encContentAlg)
                .setKeyId(encKeyId)
                .setCustomDataIntercepter(new CBORCryptoUtils.Intercepter() {

                    @Override
                    public CBORObject getData() {
                        return unencryptedData.mapObject;
                    }
                    
                }).encrypt(map.encode(), new CBORTag(AUTHZ_RESPONSE_ID, new CBORMap()))
            .encode();
    }
}

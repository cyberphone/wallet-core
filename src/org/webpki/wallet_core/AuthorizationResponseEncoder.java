package org.webpki.wallet_core;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.OffsetDateTime;

import java.util.EnumSet;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORAsymKeyEncrypter;
import org.webpki.cbor.CBORAsymKeySigner;
import org.webpki.cbor.CBORBytes;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORFloat;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;
import org.webpki.cbor.CBORUtil;

import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

public class AuthorizationResponseEncoder {

    public static interface LogSignedData {
        public void signedData(CBORObject cborObject);
    }

    enum PARAMETERS {setUnencryptedData,
                     setSignatureParameters,
                     setEncryptionParameters,
                     setPlatformData,
                     setWalletData,
                     setAccountId,
                     setSerialNumber}

    
    private EnumSet<PARAMETERS> found = EnumSet.noneOf(PARAMETERS.class);

    private void set(PARAMETERS parameter) {
        if (!found.add(parameter)) {
            walletError("Already used \"%s\"", parameter);
        }
    }

    private CBORMap map= new CBORMap();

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

    public AuthorizationResponseEncoder() {
    }

    public AuthorizationResponseEncoder setUnencryptedData(UnencryptedData unencryptedData) {
        set(PARAMETERS.setUnencryptedData);
        this.unencryptedData = unencryptedData;
        return this;
    }

    public AuthorizationResponseEncoder setSignatureParameters(PrivateKey authzPrivateKey, 
                                                               PublicKey authzPublicKey) {
        set(PARAMETERS.setSignatureParameters);
        this.authzPrivateKey = authzPrivateKey;
        this.authzPublicKey = authzPublicKey;
        return this;
    }

    public AuthorizationResponseEncoder
        setEncryptionParameters(PublicKey encPublicKey,
                                ContentEncryptionAlgorithms encContentAlg,
                                KeyEncryptionAlgorithms encKeyAlg,
                                CBORObject encKeyId) {
        set(PARAMETERS.setEncryptionParameters);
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

    public AuthorizationResponseEncoder setPlatformData(String platform, String platformVersion) {
        set(PARAMETERS.setPlatformData);
        this.platform = platform;
        this.platformVersion = platformVersion;
        return this;
    }

    public AuthorizationResponseEncoder setAccountId(String accountId) {
        set(PARAMETERS.setAccountId);
        this.accountId = accountId;
        return this;
    }

    public AuthorizationResponseEncoder setSerialNumber(String serialNumber) {
        set(PARAMETERS.setSerialNumber);
        this.serialNumber = serialNumber;
        return this;
    }

    public AuthorizationResponseEncoder setWalletData(String wallet, String walletVersion) {
        set(PARAMETERS.setWalletData);
        this.wallet = wallet;
        this.walletVersion = walletVersion;
        return this;
    }

    public AuthorizationResponseEncoder setLocation(double latitude, double longitude) {
        this.location = new CBORArray().add(new CBORFloat(latitude)).add(new CBORFloat(longitude));
        return this;
    }

    // For debug and testing only.
    AuthorizationResponseEncoder setFixedInstanceKey(byte[] instanceKey) {
        this.instanceKey = instanceKey;
        return this;
    }

    private CBORArray createArray(String first, String second) {
        return new CBORArray().add(new CBORString(first)).add(new CBORString(second));
    }

    public byte[] encode() {
        for (PARAMETERS parameter : PARAMETERS.values()) {
            if (!found.contains(parameter)) {
                walletError("Missing call to \"%s\"", parameter);
            }
        }
        CBORObject authorizationResponse = new CBORAsymKeySigner(authzPrivateKey)
            .setPublicKey(authzPublicKey)
            .sign(new CBORTag(AUTHZ_RESPONSE_SIG_ID, map
                .set(UNENCRYPTED_DATA_LBL, unencryptedData.mapObject)
                .set(TIME_STAMP_LBL, 
                    CBORUtil.createDateTime(timeStamp == null ?
                                         OffsetDateTime.now() : timeStamp, false, false))
                .set(PLATFORM_DATA_LBL, createArray(platform, platformVersion))
                .set(WALLET_DATA_LBL, createArray(wallet, walletVersion))
                .set(RESPONSE_ENCRYPTION_LBL, new CBORMap()
                    .set(ALGORITHM_LBL, new CBORInt(encContentAlg.getCoseAlgorithmId()))
                    .set(INSTANCE_KEY_LBL, new CBORBytes(instanceKey)))
                .setDynamic((wr) -> location == null ? wr : wr.set(LOCATION_LBL, location))
                .set(SERIAL_NUMBER_LBL, new CBORString(serialNumber))
                .set(ACCOUNT_ID_LBL, new CBORString(accountId))));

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
                
            })
            .encrypt(map.encode(), new CBORTag(AUTHZ_RESPONSE_ID, new CBORMap()))
            .encode();
    }

}

package org.webpki.wallet_core;

import java.security.PrivateKey;
import java.security.PublicKey;

import java.security.interfaces.RSAKey;

import java.time.OffsetDateTime;

import java.util.EnumSet;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORAsymKeyEncrypter;
import org.webpki.cbor.CBORAsymKeySigner;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;
import org.webpki.cbor.CBORUtil;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;
import org.webpki.crypto.CryptoRandom;

public class AuthorizationResponseEncoder {

    enum PARAMETERS {
        setUnencryptedData(true),
        setSignatureParameters(true),
        setEncryptionParameters(true),
        setPlatformData(true),
        setWalletData(true),
        setAccountId(true),
        setSerialNumber(true),

        encode(false),
        setLocation(false),
        setTimeStamp(false);

        boolean mandatory;

        PARAMETERS(boolean mandatory) {
            this.mandatory = mandatory;
        }
    }

    private EnumSet<PARAMETERS> found = EnumSet.noneOf(PARAMETERS.class);

    private void set(PARAMETERS parameter) {
        if (!found.add(parameter)) {
            walletError(ERROR_MULTIPLE_CALLS, parameter);
        }
    }

    private CBORMap map = new CBORMap();

    private CBORMap signedData;
    public CBORMap getSignedData() {
        return signedData;
    }

    private void rsaTest(PublicKey publicKey) {
        if (publicKey instanceof RSAKey) {
            walletError(RSA_ALGORITHMS_NOT_SUPPORTED);
        }
    }

    private UnencryptedData unencryptedData;

    private String accountId;
    private String serialNumber;

    private PrivateKey authzPrivateKey;
    private AsymSignatureAlgorithms authzAlg;
    private PublicKey authzPublicKey;
    private CBORObject optionalAuthzKeyId;

    private PublicKey encPublicKey;
    private ContentEncryptionAlgorithms encContentAlg;
    private KeyEncryptionAlgorithms encKeyAlg;
    private CBORObject optionalEncKeyId;

    private OffsetDateTime timeStamp;

    private PlatformData platformData;

    private WalletData walletData;

    private ResponseEncryption responseEncryption;

    private Location location;

    public AuthorizationResponseEncoder() {
    }

    public AuthorizationResponseEncoder setUnencryptedData(UnencryptedData unencryptedData) {
        set(PARAMETERS.setUnencryptedData);
        this.unencryptedData = unencryptedData;
        return this;
    }

    /**
     * Set authorization parameters.
     * <p>
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * </p>
     * If ${CredentialDatabaseEntry.AUTHZ_KEY_ID_NAME} is defined, the signature object will
     * not contain any ${CredentialDatabaseEntry.AUTHZ_PUBLIC_KEY_NAME}.
     * @param authzPrivateKey See: ${CredentialDatabaseEntry.AUTHZ_KEY_HANDLE_NAME}
     * @param authzAlg See: ${CredentialDatabaseEntry.AUTHZ_ALG_NAME}
     * @param authzPublicKey See: ${CredentialDatabaseEntry.AUTHZ_PUBLIC_KEY_NAME}
     * @param optionalAuthzKeyId See: ${CredentialDatabaseEntry.AUTHZ_KEY_ID_NAME}
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setSignatureParameters(PrivateKey authzPrivateKey,
                                                               AsymSignatureAlgorithms authzAlg,
                                                               PublicKey authzPublicKey,
                                                               CBORObject optionalAuthzKeyId) {
        if (authzPublicKey == null) {
            walletError(ERROR_MUST_NOT_BE_NULL, CredentialDatabaseEntry.AUTHZ_PUBLIC_KEY_NAME);
        }
        rsaTest(authzPublicKey);
        if (optionalAuthzKeyId != null) {
            authzPublicKey = null;
        }
        set(PARAMETERS.setSignatureParameters);
        this.authzPrivateKey = authzPrivateKey;
        this.authzAlg = authzAlg;
        this.authzPublicKey = authzPublicKey;
        this.optionalAuthzKeyId = optionalAuthzKeyId;
        return this;
    }

    public AuthorizationResponseEncoder
        setEncryptionParameters(PublicKey encPublicKey,
                                ContentEncryptionAlgorithms encContentAlg,
                                KeyEncryptionAlgorithms encKeyAlg,
                                CBORObject optionalEncKeyId) {
        set(PARAMETERS.setEncryptionParameters);
        rsaTest(encPublicKey);
        this.encPublicKey = encPublicKey;
        this.encContentAlg = encContentAlg;
        this.encKeyAlg = encKeyAlg;
        this.optionalEncKeyId = optionalEncKeyId;
        return this;
    }

    public AuthorizationResponseEncoder setDebugTimeStamp(OffsetDateTime timeStamp) {
        set(PARAMETERS.setTimeStamp);
        this.timeStamp = timeStamp;
        return this;
    }

    public AuthorizationResponseEncoder setPlatformData(PlatformData platformDate) {
        set(PARAMETERS.setPlatformData);
        this.platformData = platformDate;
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

    public AuthorizationResponseEncoder setWalletData(WalletData walletData) {
        set(PARAMETERS.setWalletData);
        this.walletData = walletData;
        return this;
    }

    public AuthorizationResponseEncoder setOptionalLocation(Location location) {
        set(PARAMETERS.setLocation);
        this.location = location;
        return this;
    }

    // For debug and testing only.
    AuthorizationResponseEncoder setDebugResponseEncryption(ResponseEncryption responseEncryption) {
        this.responseEncryption = responseEncryption;
        return this;
    }

    public CBORObject encode() {
        set(PARAMETERS.encode);
        for (PARAMETERS parameter : PARAMETERS.values()) {
            if (!found.contains(parameter) && parameter.mandatory) {
                walletError(ERROR_MISSING_CALL, parameter);
            }
        }
        if (responseEncryption == null) {
            responseEncryption = 
                new ResponseEncryption(encContentAlg,
                                       CryptoRandom.generateRandom(encContentAlg.getKeyLength()));
        }
        new CBORAsymKeySigner(authzPrivateKey, authzAlg)
            .setPublicKey(authzPublicKey)
            .setKeyId(optionalAuthzKeyId)
            .sign(map
                .set(UNENCRYPTED_DATA_LBL, unencryptedData.mapObject)
                .set(TIME_STAMP_LBL, 
                    CBORUtil.createDateTime(timeStamp == null ?
                                         OffsetDateTime.now() : timeStamp, false, false))
                .set(PLATFORM_DATA_LBL, platformData.arrayObject)
                .set(WALLET_DATA_LBL, walletData.arrayObject)
                .set(RESPONSE_ENCRYPTION_LBL, responseEncryption.mapObject)
                .setDynamic((wr) -> location == null ? wr : wr.set(LOCATION_LBL, location.arrayObject))
                .set(SERIAL_NUMBER_LBL, new CBORString(serialNumber))
                .set(ACCOUNT_ID_LBL, new CBORString(accountId)));

        // Save SignedAuthorization before it gets manipulated.
        signedData = map.clone().getMap();

        // Remove UnencryptedData from the object that is to be encrypted.
        map.remove(UNENCRYPTED_DATA_LBL);

        // Encrypt and create the final result.
        return new CBORAsymKeyEncrypter(encPublicKey, 
                                        encKeyAlg,
                                        encContentAlg)
            .setKeyId(optionalEncKeyId)
            .setPublicKeyOption(optionalEncKeyId == null)
            .setCustomDataIntercepter(new CBORCryptoUtils.Intercepter() {

                @Override
                public CBORObject getData() {
                    return unencryptedData.mapObject;
                }
                
            }).encrypt(map.encode(), new CBORTag(AUTHZ_RESPONSE_ID, new CBORMap()));
    }
}

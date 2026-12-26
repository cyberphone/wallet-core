package org.webpki.wallet_core;

import java.security.PrivateKey;
import java.security.PublicKey;

import java.security.interfaces.RSAKey;

import java.time.OffsetDateTime;

import java.util.EnumSet;

import static org.webpki.wallet_core.MessageCommon.*;
import static org.webpki.wallet_core.WalletConstants.*;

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

/**
 * The <code>AuthorizationResponseEncoder</code> class is used by the
 * <code>wallet</code> for creating a payer authorization object.
 * See: (${payer-authorization}).
<div>@Sample@</div>
 */
public class AuthorizationResponseEncoder {

    static enum PARAMETERS {
        setUnencryptedData(true),
        setAccountId(true),
        setSerialNumber(true),
        setDeviceData(true),
        setPlatformData(true),
        setWalletData(true),
        setSignatureParameters(true),
        setEncryptionParameters(true),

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

    private CBORMap signedAuthorization;

    /**
     * Get authorization signature object.
     * 
     * See: ${signed-authorization}.
     * @return {@link CBORMap}.
     */
    public CBORMap getSignedAuthorization() {
        if (signedAuthorization == null) {
            walletError("\"getSignedAuthorization()\" must only be called after \"encode()\"");
        }
        return signedAuthorization;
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

    private DeviceData deviceData;

    private PlatformData platformData;

    private WalletData walletData;

    private ResponseEncryption responseEncryption;

    private Location location;

    /**
     * Constructor.
     */
    public AuthorizationResponseEncoder() {
    }

    /**
     * Set authorization signature parameters.
     * <p>
     * This <i>mandatory</i> method must be called <i>before</i> invoking {@link #encode()}.
     * </p>
     * <p>
     * If ${CredentialDatabase.AUTHZ_KEY_ID_NAME} is defined (not <code>null</code>),
     * the encoded signature object (${signature-validation}) will not
     * contain a ${CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME}.
     * </p>
     * @param authzPrivateKey See: ${CredentialDatabase.AUTHZ_KEY_HANDLE_NAME}
     * @param authzAlg See: ${CredentialDatabase.AUTHZ_ALG_NAME}
     * @param authzPublicKey See: ${CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME}
     * @param optionalAuthzKeyId See: ${CredentialDatabase.AUTHZ_KEY_ID_NAME} and 
     * {@link CBORCryptoUtils#getThumbPrint(PublicKey)}
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setSignatureParameters(PrivateKey authzPrivateKey,
                                                               AsymSignatureAlgorithms authzAlg,
                                                               PublicKey authzPublicKey,
                                                               CBORObject optionalAuthzKeyId) {
        if (authzPublicKey == null) {
            walletError(ERROR_MUST_NOT_BE_NULL, CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME);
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

    /**
     * Set authorization encryption parameters.
     * 
     * This <i>mandatory</i> method must be called <i>before</i> invoking {@link #encode()}.
     * <p>
     * If ${CredentialDatabase.ENC_KEY_ID_NAME} is defined (not <code>null</code>),
     * the ${KeyEncryption.PUBLIC_KEY_NAME} will be not be featured in
     * the encryption object (${key-encryption}).
     * </p>
     * @param encPublicKey See: ${CredentialDatabase.ENC_PUBLIC_KEY_NAME}
     * @param encContentAlg See: ${CredentialDatabase.ENC_CONTENT_ALG_NAME}
     * @param encKeyAlg See: ${CredentialDatabase.ENC_KEY_ALG_NAME}
     * @param optionalEncKeyId See: ${CredentialDatabase.ENC_KEY_ID_NAME}
     * @return <code>this</code>
     */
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

    /**
     * Set unencrypted data.
     * @param unencryptedData See: ${SignedAuthorization.UNENCRYPTED_DATA_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setUnencryptedData(UnencryptedData unencryptedData) {
        set(PARAMETERS.setUnencryptedData);
        this.unencryptedData = unencryptedData;
        return this;
    }

    /**
     * Set a fixed timestamp for testing purposes.
     * @param timeStamp See: ${SignedAuthorization.TIME_STAMP_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setDebugTimeStamp(OffsetDateTime timeStamp) {
        set(PARAMETERS.setTimeStamp);
        this.timeStamp = timeStamp;
        return this;
    }

    /**
     * Set a fixed response encryption for testing purposes.
     * @param responseEncryption See: ${SignedAuthorization.RESPONSE_ENCRYPTION_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setDebugResponseEncryption(ResponseEncryption responseEncryption) {
        this.responseEncryption = responseEncryption;
        return this;
    }

    /**
     * Set device data.
     * 
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * @param deviceData See: ${SignedAuthorization.DEVICE_DATA_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setDeviceData(DeviceData deviceData) {
        set(PARAMETERS.setDeviceData);
        this.deviceData = deviceData;
        return this;
    }

    /**
     * Set platform data.
     * 
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * @param platformData See: ${SignedAuthorization.PLATFORM_DATA_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setPlatformData(PlatformData platformData) {
        set(PARAMETERS.setPlatformData);
        this.platformData = platformData;
        return this;
    }

    /**
     * Set account identifier.
     *
     * <code>accountId</code> is assigned to the set of data that is <i>encrypted</i>.
     *
     * <p>
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * </p>
     * @param accountId See: ${SignedAuthorization.ACCOUNT_ID_NAME}
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setAccountId(String accountId) {
        set(PARAMETERS.setAccountId);
        this.accountId = accountId;
        return this;
    }

    /**
     * Set serial number.
     * 
     * <code>serialNumber</code> is assigned to the set of data that is <i>encrypted</i>.
     *
     * <p>
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * </p>
     * @param serialNumber See: ${SignedAuthorization.SERIAL_NUMBER_NAME}
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setSerialNumber(String serialNumber) {
        set(PARAMETERS.setSerialNumber);
        this.serialNumber = serialNumber;
        return this;
    }

    /**
     * Set wallet data.
     * 
     * This <i>mandatory</i> method must be called <i>before</i> calling {@link #encode()}.
     * @param walletData See: ${SignedAuthorization.WALLET_DATA_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setWalletData(WalletData walletData) {
        set(PARAMETERS.setWalletData);
        this.walletData = walletData;
        return this;
    }

    /**
     * Set <i>optional</i> location data.
     * 
     * If <code>optionalLocation</code> is set to <code>null</code>,
     * location data will be not be featured in the signature object. 
     * @param optionalLocation See: ${SignedAuthorization.LOCATION_NAME}.
     * @return <code>this</code>
     */
    public AuthorizationResponseEncoder setLocation(Location optionalLocation) {
        set(PARAMETERS.setLocation);
        this.location = optionalLocation;
        return this;
    }

    /**
     * Create <code>Authorization Response</code> object.
     *
     * This method must be called <i>after</i> the <code>set*</code> methods have been called.
     * <p>
     * See: ${authorization-response}.
     * </p>
     * @return Response encoded as {@link CBORObject}
     */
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
        var map = new CBORMap();
        new CBORAsymKeySigner(authzPrivateKey, authzAlg)
            .setPublicKey(authzPublicKey)
            .setKeyId(optionalAuthzKeyId)
            .sign(map
                .set(UNENCRYPTED_DATA_LBL, unencryptedData.mapObject)
                .set(TIME_STAMP_LBL, 
                    CBORUtil.createDateTime(timeStamp == null ?
                                         OffsetDateTime.now() : timeStamp, false, false))
                .set(DEVICE_DATA_LBL, deviceData.arrayObject)
                .set(PLATFORM_DATA_LBL, platformData.arrayObject)
                .set(WALLET_DATA_LBL, walletData.arrayObject)
                .set(RESPONSE_ENCRYPTION_LBL, responseEncryption.mapObject)
                .setDynamic((wr) -> location == null ? wr : wr.set(LOCATION_LBL, location.arrayObject))
                .set(SERIAL_NUMBER_LBL, new CBORString(serialNumber))
                .set(ACCOUNT_ID_LBL, new CBORString(accountId)));

        // Save SignedAuthorization before it gets manipulated.
        signedAuthorization = map.clone().getMap();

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

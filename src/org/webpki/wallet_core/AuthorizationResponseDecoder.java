package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;
import static org.webpki.wallet_core.WalletConstants.*;

import java.security.PublicKey;

import java.time.OffsetDateTime;

import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORCryptoConstants;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORDecoder;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

import org.webpki.crypto.AsymSignatureAlgorithms;

/**
 * <code>AuthorizationResponseDecoder</code> represents the core
 * class for relying parties consuming wallet authorizations.
 * See: ${authorization-processing}.
<div>@Sample@</div>
 */
public class AuthorizationResponseDecoder extends TableExecutor {

    private Object customObject;

    /**
     * Get custom object.
     * 
     * Get a custom object intended for usage after the call to {@link #decode(CBORObject)} has been executed.
     * @return the <i>optional</i> data set by {@link #setCustomObject(Object)}  
     */
    public Object getCustomObject() {
        return customObject;
    }

    /**
     * Set custom object.
     * @param customObject Any Java object as well as <code>null</code>.
     * @see getCustomObject
     */
    public void setCustomObject(Object customObject) {
        this.customObject = customObject;
    }

    private UnencryptedData unencryptedData;

    private OffsetDateTime timeStamp;
    /**
     * Get time-stamp.
     * @return See: ${SignedAuthorization.TIME_STAMP_NAME}
     */
    public OffsetDateTime getTimeStamp() {
        return timeStamp;
    }

    private String accountId;
    /**
     * Get account Id.
     * @return See: ${SignedAuthorization.ACCOUNT_ID_NAME}
     */
    public String getAccountId() {
        return accountId;
    }

    private Location location;
    /**
     * Get location.
     * 
     * Optional location information.
     * @return See: ${SignedAuthorization.LOCATION_NAME}
     */
    public Location getLocation() {
        return location;
    }

    private DeviceData deviceData;
    /**
     * Get device data.
     * @return See: ${SignedAuthorization.DEVICE_DATA_NAME}
     */
    public DeviceData getDeviceData() {
        return deviceData;
    }

    private PlatformData platformData;
    /**
     * Get platform data.
     * @return See: ${SignedAuthorization.PLATFORM_DATA_NAME}
     */
    public PlatformData getPlatformData() {
        return platformData;
    }

    private WalletData walletData;
    /**
     * Get wallet data.
     * @return See: ${SignedAuthorization.WALLET_DATA_NAME}
     */
    public WalletData getWalletData() {
        return walletData;
    }

    private ResponseEncryption responseEncryption;
    /**
     * Get response encryption.
     * @return See: ${SignedAuthorization.RESPONSE_ENCRYPTION_NAME}
     */
    public ResponseEncryption getResponseEncryption() {
        return responseEncryption;
    }

    private String serialNumber;
    /**
     * Get serial number.
     * @return See: ${SignedAuthorization.SERIAL_NUMBER_NAME}
     */
    public String getSerialNumber() {
        return serialNumber;
    }

    /**
     * Get payee host.
     * @return See: ${UnencryptedData.PAYEE_HOST_NAME}
     */
    public String getPayeeHost() {
        return unencryptedData.payeeHost;
    }

    /**
     * Get language.
     * @return See: ${UnencryptedData.LANGUAGE_NAME}
     */
    public String getLanguage() {
        return unencryptedData.language;
    }

    /**
     * Get provider information.
     * @return See: ${UnencryptedData.PROVIDER_INFO_NAME}
     */
    public ProviderInfo getProviderInfo() {
        return unencryptedData.providerInfo;
    }

    /**
     * Get payment request.
     * @return See: ${UnencryptedData.PAYMENT_REQUEST_NAME}
     */
    public PaymentRequest getPaymentRequest() {
        return unencryptedData.paymentRequest;
    }

    /**
     * <code>CredentialRetrival</code> provides an interface for
     * retrieving credentials.
     */
    public static interface CredentialRetrival {
        /** 
         * Lookup of credential data needed for valdating 
         * the authorization.
         * 
         * @param optionalAuthzPublicKey ${CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME} or
         * <code>null</code> if ${CredentialDatabase.AUTHZ_KEY_ID_NAME} is defined.
         * @param optionalAuthzKeyId ${CredentialDatabase.AUTHZ_KEY_ID_NAME}.
         * May be <code>null</code>.
         * @param authzAlg ${CredentialDatabase.AUTHZ_ALG_NAME}.
         * @param instance Current decoder instance.
         * @return Signature validation public key. See: ${signed-authorization}.
         * @see CBORCryptoUtils#getThumbPrint(PublicKey)
         */
        public PublicKey lookup(PublicKey optionalAuthzPublicKey, 
                                CBORObject optionalAuthzKeyId, 
                                AsymSignatureAlgorithms authzAlg,
                                AuthorizationResponseDecoder instance);
    }

    private CredentialRetrival credentialRetrival;

    private CBORAsymKeyDecrypter.KeyLocator decryptionKeyLocator;

    private AuthorizationResponseDecoder authorizationResponseDecoder;

    /**
     * Constructor.
     *
     * Note that the <code>get*()</code> methods will return <code>null</code> if called 
     * before {@link #decode(CBORObject)} has been invoked.
     */
    public AuthorizationResponseDecoder() {
        authorizationResponseDecoder = this;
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
            walletError("\"getSignedAuthorization()\" must only be called after \"decode()\"");
        }
        return signedAuthorization;
    }
    /**
     * Set credential retrieval interface.
     * @param credentialRetrival Interface.
     * @return <code>this</code>
     */
    public AuthorizationResponseDecoder
        setCredentialRetrival(CredentialRetrival credentialRetrival) {
            this.credentialRetrival = credentialRetrival;
        return this;
    }

    /**
     * Set decryption key locator interface.
     * @param decryptionKeyLocator Interface.
     * @return <code>this</code>
     */
    public AuthorizationResponseDecoder
        setDecryptionKeyLocator(CBORAsymKeyDecrypter.KeyLocator decryptionKeyLocator) {
            this.decryptionKeyLocator = decryptionKeyLocator;
        return this;
    }

    /**
     * Decode authorization data.
     * <p>
     * After the {@link AuthorizationResponseDecoder} has been constructed and the mandatory
     * methods {@link #setDecryptionKeyLocator(CBORAsymKeyDecrypter.KeyLocator)} and 
     * {@link #setCredentialRetrival(CredentialRetrival)} has been
     * called, {@link #decode(CBORObject)} must be invoked in order to finalize the decoding process.
     * </p>
     * <p>
     * Note: the <code>get*()</code> methods <b>must not</b> be called before
     * {@link #decode(CBORObject)} has been invoked.
     * </p>
     * <p>
     * Note: the signature-key belong to a specific user and account and must therefore
     * be retrieved through an external interface 
     * defined by {@link #setCredentialRetrival(CredentialRetrival)},
     * which in most cases would involve a database lookup.
     * Since this interface has access to the decoded data, it may also
     * return a value to the decoder instance (through {@link #setCustomObject(Object)}), which can
     * be used for a subsequent step where the pending payment request is processed,
     * as shown in the introductory sample code.
     * </p>
     * <p>
     * For credentialling schemes using inline public keys, the external interface
     * may simply return the <code>optionalAuthzPublicKey</code>.<br>
     * See {@link CredentialRetrival#lookup(PublicKey, CBORObject, AsymSignatureAlgorithms, AuthorizationResponseDecoder)}.<br>
     * This makes it possible to perform all database-related processing in a subsequent
     * single step. However, this may not be ideal: a "Payment Engine" would in many
     * cases benefit from being <i>independent</i> of the specific authorization method,
     * permitting it to be reused for online banking applications etc. 
     * </p>
     * @throws WalletException, CBORException, CryptoException
     * @param authorizationResponse Wallet authorization object. 
     * @return The decrypted signed data.  Mainly intended for debugging and logging.
     */
    public CBORMap decode(CBORObject authorizationResponse) {
        if (decryptionKeyLocator == null) {
            walletError(ERROR_MISSING_CALL, "setDecryptionKeyLocator");
        }
        if (credentialRetrival == null) {
            walletError(ERROR_MISSING_CALL, "setCredentialRetrival");
        }
        CBORMap decryptedData = CBORDecoder.decode(new CBORAsymKeyDecrypter(decryptionKeyLocator)
            .setTagPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject object) {
                String id = object.getTag().getCOTX().id;
                if (!id.equals(AUTHZ_RESPONSE_ID)) {
                    walletError(ERROR_UNKNOWN_AUTHZ_METHOD, id);
                }
            }
    
        }).setCustomDataPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject customData) {
                unencryptedData = new UnencryptedData(customData);
            }
                                
        }).decrypt(authorizationResponse)).getMap();

        // Reassemble SignedAuthorization.
        signedAuthorization = new CBORMap().set(UNENCRYPTED_DATA_LBL, 
                unencryptedData.mapObject).merge(decryptedData);

        // Retrieve all data.  Note that UnencryptedData is already decoded.
        accountId = signedAuthorization.get(ACCOUNT_ID_LBL).getString();
        serialNumber = signedAuthorization.get(SERIAL_NUMBER_LBL).getString();
        deviceData = new DeviceData(signedAuthorization.get(DEVICE_DATA_LBL));
        platformData = new PlatformData(signedAuthorization.get(PLATFORM_DATA_LBL));
        walletData = new WalletData(signedAuthorization.get(WALLET_DATA_LBL));
        responseEncryption = new ResponseEncryption(signedAuthorization.get(INSTANCE_KEY_LBL));
        location = signedAuthorization.containsKey(LOCATION_LBL) ?
            new Location(signedAuthorization.get(LOCATION_LBL)) : null;
        timeStamp = signedAuthorization.get(TIME_STAMP_LBL).getDateTime();

        // Since the data was successfully retrieved, we can now verify the signature.
        new CBORAsymKeyValidator(new CBORAsymKeyValidator.KeyLocator() {

            @Override
            public PublicKey locate(PublicKey optionalAuthzPublicKey, 
                                    CBORObject optionalAuthzKeyId, 
                                    AsymSignatureAlgorithms SignatureAlgorithm) {
                if (optionalAuthzPublicKey ==  null ^ optionalAuthzKeyId != null) {
                    walletError("Signed data must specify either \"%s\" or \"%s\"",
                                CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME,
                                CredentialDatabase.AUTHZ_KEY_ID_NAME);
                }
                return credentialRetrival.lookup(optionalAuthzPublicKey, 
                                                 optionalAuthzKeyId,
                                                 SignatureAlgorithm,
                                                 authorizationResponseDecoder);
            }
        }).validate(signedAuthorization);
        signedAuthorization.checkForUnread();
        return signedAuthorization;
    }

    //============================================================//
    //                  Documentation Support                     //
    //============================================================//

    static final String CUSTOM_DATA_NAME    = "customData";
    static final String ALGORITHM_NAME      = SignatureContainer.ALGORITHM_NAME;
    static final String CIPHER_TEXT_NAME    = "cipherText";
    static final String IV_NAME             = "iv";
    static final String TAG_NAME            = "tag";
    static final String KEY_ENCRYPTION_NAME = "keyEncryption";

    @Override
    String getTableString() {
        return new Table()

            .add(CBORCryptoConstants.CXF_CUSTOM_DATA_LBL, CUSTOM_DATA_NAME, Types.MAP,
                "CEF custom (<i>unencrypted</i>) data in the form of a copy of the " +
                "${href.signed-authorization} object where all <code>map</code> objects " +
                "except for the ${href.unencrypted-data} object have been removed." +
                "<div style='padding-top:0.5em'>See also ${href.decryption}.</div>")

            .add(CBORCryptoConstants.CXF_ALGORITHM_LBL, ALGORITHM_NAME, Types.INT32,
                "Copy of the " +
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.ENC_CONTENT_ALG_NAME) +
                " attribute of the selected payment credential in the " +
                "${href.credential-database}.")

            .add(CBORCryptoConstants.CEF_IV_LBL, IV_NAME, Types.BSTR,
                "Encryption algorithm initialization vector (IV).")

            .add(CBORCryptoConstants.CEF_TAG_LBL, TAG_NAME, Types.BSTR,
                "Encryption algorithm tag.")

            .add(CBORCryptoConstants.CEF_KEY_ENCRYPTION_LBL, KEY_ENCRYPTION_NAME, Types.MAP,
                "Holds the CEF ${href.key-encryption} object.")

            .add(CBORCryptoConstants.CEF_CIPHER_TEXT_LBL, CIPHER_TEXT_NAME, Types.BSTR,
                "Encrypted version of the outermost <code>map</code> object " +
                "of the ${href.signed-authorization} object " +
                "where the ${href.unencrypted-data} object has been removed." +
                "<div style='padding-top:0.5em'>See also ${href.decryption}.</div>")

            .getTableString();
    }

    @Override
    String getTitle() {
        return "Authorization Response";
    }

    @Override
    String getBeforeText() {
        return "An " + getTitle() + " consists of a single ${href.cef} object, where the " +
            "outermost element is a ${href.cotx} wrapper as follows:" +
            "<div class='webpkifloat'><div style='padding:1em 2em'>" +
            "<code>1010([&quot;" + AUTHZ_RESPONSE_ID + "&quot;,&nbsp;{<br></code>" +
            "<div style='padding:1em 0 1em 2em'><i>CEF container...</i></div>" +
            "<code>}])</code>" +
            "</div></div>" +
            "The identity string of the COTX wrapper is a copy of the " +
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.AUTHZ_METHOD_NAME) +
            " of the selected credential." +
            "<div style='padding-top:0.5em'>" +
            "The CEF container <code>map</code> labels for the universal authorization " +
            "method covered by this specification, are as follows:</div>";
    }

    @Override
    String getAfterText() {
        return "See also ${href.authorization-processing}.";
    }
}

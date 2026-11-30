package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import java.security.PublicKey;
import java.time.OffsetDateTime;

import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORDecoder;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

import org.webpki.crypto.AsymSignatureAlgorithms;

public class AuthorizationResponseDecoder {

    private Object customObject;
    public Object getCustomObject() {
        return customObject;
    }

    public void setCustomObject(Object customObject) {
        this.customObject = customObject;
    }

    private UnencryptedData unencryptedData;

    private OffsetDateTime timeStamp;
    public OffsetDateTime getTimeStamp() {
        return timeStamp;
    }

    private String accountId;
    public String getAccountId() {
        return accountId;
    }

    private Location location;
    public Location getLocation() {
        return location;
    }

    private WalletData walletData;
    public WalletData getWalletData() {
        return walletData;
    }

    private PlatformData platformData;
    public PlatformData getPlatformData() {
        return platformData;
    }

    private ResponseEncryption responseEncryption;
    public ResponseEncryption getResponseEncryption() {
        return responseEncryption;
    }

    private String serialNumber;
    public String getSerialNumber() {
        return serialNumber;
    }

    public String getPayeeHost() {
        return unencryptedData.payeeHost;
    }

    public String getLanguage() {
        return unencryptedData.language;
    }

    public ProviderInfo getProviderInfo() {
        return unencryptedData.providerInfo;
    }

    public PaymentRequest getPaymentRequest() {
        return unencryptedData.paymentRequest;
    }

    public static interface CredentialRetrival {
        public PublicKey lookup(PublicKey optionalPublicKey, 
                                CBORObject optionalKeyId, 
                                AsymSignatureAlgorithms algorithm,
                                AuthorizationResponseDecoder authorizationResponseDecoder);
    }

    private CredentialRetrival credentialRetrival;

    private CBORAsymKeyDecrypter.KeyLocator encryptionKeyLocator;

    private AuthorizationResponseDecoder authorizationResponseDecoder;

    public AuthorizationResponseDecoder() {
        authorizationResponseDecoder = this;
    }

    public AuthorizationResponseDecoder
        setCredentialRetrival(CredentialRetrival credentialRetrival) {
            this.credentialRetrival = credentialRetrival;
        return this;
    }

    public AuthorizationResponseDecoder
        setEncryptionKeyLocator(CBORAsymKeyDecrypter.KeyLocator encryptionKeyLocator) {
            this.encryptionKeyLocator = encryptionKeyLocator;
        return this;
    }

    public CBORMap decode(CBORObject authorizationResponse) {
        CBORMap decryptedData = CBORDecoder.decode(new CBORAsymKeyDecrypter(encryptionKeyLocator)
            .setTagPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject object) {
                String id = object.getTag().getCOTX().id;
                if (!id.equals(AUTHZ_RESPONSE_ID)) {
                    walletError(ERROR_UNEXPECTED_REQUEST_ID, id);
                }
            }
    
        }).setCustomDataPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject customData) {
                unencryptedData = new UnencryptedData(customData);
            }
                                
        }).decrypt(authorizationResponse)).getMap();

        // Reassemble SignedAuthorization.
        CBORMap signedAuthorization = new CBORMap().set(UNENCRYPTED_DATA_LBL, 
                unencryptedData.mapObject).merge(decryptedData);

        // Retrieve all data.  Note that UnencryptedData is already decoded.

        accountId = signedAuthorization.get(ACCOUNT_ID_LBL).getString();
        serialNumber = signedAuthorization.get(SERIAL_NUMBER_LBL).getString();
        walletData = new WalletData(signedAuthorization.get(WALLET_DATA_LBL));
        platformData = new PlatformData(signedAuthorization.get(PLATFORM_DATA_LBL));
        responseEncryption = new ResponseEncryption(signedAuthorization.get(INSTANCE_KEY_LBL));
        location = signedAuthorization.containsKey(LOCATION_LBL) ?
            new Location(signedAuthorization.get(LOCATION_LBL)) : null;
        timeStamp = signedAuthorization.get(TIME_STAMP_LBL).getDateTime();
 //       signedAuthorization.remove(TIME_STAMP_LBL);

        // Since the data was successfully retrieved, we can now verify the signature.
        // 
        // Note: the signature-key belong to a specific user and account and must therefore
        // be found through an external interface which in most cases would invoke a
        // database.  This interface has access to all retrieved data and may also
        // return a value to the decoder instance which can be used for the next steps
        // where the payment request is actually processeed.
        //
        // However, for credentialling schemes using inline public keys, the external
        // interface may only return the optionalPublicKey.
        if (credentialRetrival == null) {
            walletError("setCredentialRetrival() missing");
        }
        new CBORAsymKeyValidator(new CBORAsymKeyValidator.KeyLocator() {

            @Override
            public PublicKey locate(PublicKey optionalPublicKey, 
                                    CBORObject optionalKeyId, 
                                    AsymSignatureAlgorithms algorithm) {
                return credentialRetrival.lookup(optionalPublicKey, 
                                                 optionalKeyId,
                                                 algorithm,
                                                 authorizationResponseDecoder);
            }
        }).validate(signedAuthorization);
        signedAuthorization.checkForUnread();
        return signedAuthorization;
    }

    static final String ERROR_MISSING_RETRIVAL = "setCredentialRetrival() missing";
}

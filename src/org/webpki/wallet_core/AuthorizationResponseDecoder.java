package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORDecoder;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

public class AuthorizationResponseDecoder {

    public static interface LogSignedData {
        public void signedData(CBORObject cborObject);
    }

    private UnencryptedData unencryptedData;

    private String accountId;
    public String getAccountId() {
        return accountId;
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

    public String getNetworkId() {
        return unencryptedData.providerInfo.networkId;
    }

    public String getServiceLocator() {
        return unencryptedData.providerInfo.serviceLocator;
    }

    public String getCommonName() {
        return unencryptedData.paymentRequest.commonName;
    }

    public String getAmount() {
        return unencryptedData.paymentRequest.amount;
    }

    public String getCurrency() {
        return unencryptedData.paymentRequest.currency;
    }

    public String getReferenceId() {
        return unencryptedData.paymentRequest.referenceId;
    }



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
        accountId = signedAuthorization.get(ACCOUNT_ID_LBL).getString();
//        signedAuthorization.remove(TIME_STAMP_LBL);
        new CBORAsymKeyValidator(signatureKeyLocator).validate(signedAuthorization);
        return signedAuthorization;
    }

}

package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import java.io.File;
import java.io.IOException;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import java.time.OffsetDateTime;

import java.util.ArrayList;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyEncrypter;
import org.webpki.cbor.CBORAsymKeySigner;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORBytes;
import org.webpki.cbor.CBORCryptoConstants;
import org.webpki.cbor.CBORCryptoUtils;
import org.webpki.cbor.CBORDecoder;
import org.webpki.cbor.CBORDiagnosticNotation;
import org.webpki.cbor.CBORFloat;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORKeyPair;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;
import org.webpki.cbor.CBORTag;
import org.webpki.cbor.CBORUtil;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.CryptoException;
import org.webpki.crypto.KeyEncryptionAlgorithms;

import org.webpki.jose.JOSEKeyWords;
import org.webpki.json.JSONObjectReader;
import org.webpki.json.JSONParser;

import org.webpki.util.HexaDecimal;
import org.webpki.util.IO;
import org.webpki.util.UTF8;

public class CreateDocument {

    static final String SELECTED_NETWORK = "https://banknet2.org"; 

    static final String ALTERNATIVE_NETWORK = "https://cardnetwork.com";

    static final String PAYEE_HOST = "spaceshop.com";

    static final OffsetDateTime TIME_STAMP = OffsetDateTime.parse("2026-11-28T13:28:02+01:00");

    static final String PAYER_ACCOUNT = "FR7630002111110020050014382";

    static final String SERIAL_NUMBER = "010049255";

    static final String PAYEE_NAME = "Space Shop";
    static final String AMOUNT = "600.00";
    static final String CYRRENCY = "EUR";
    static final String PAYEE_REFERENCE_ID = "20261128.00079";

    static final String LANGUAGE = "en";

    static final String PLATFORM_NAME = "Android";
    static final String PLATFORM_VERSION = "17";

    static final String PROVIDER = "mybank.com";

    static final String WALLET_NAME = "Saturn";
    static final String WALLET_VERSION = "1.0.0";

    static final double LATITUDE = 38.88820;
    static final double LONGITUDE = -77.01988;

    static final String CUSTOM_OBJECT = "found a credential";

    static final String COPY_ATTRIBUTE =
        "Copy of the same attribute of the selected payment credential in " +
        "the ${href.credential-database}.";

    static final byte[] INSTANCE_KEY = HexaDecimal.decode(
        "7fdd851a3b9d2dafc5f0d00030e22b9343900cd42ede4948568a4a2ee655291a");

    static final String RECEIPT_URL = "https://" + PAYEE_HOST + 
                    "/receipts/" + PAYEE_REFERENCE_ID + ".MNloPyPahXxr43flXzufdQ";

    static final ContentEncryptionAlgorithms ENC_CONTENT_ALG = ContentEncryptionAlgorithms.A256GCM;
    static final KeyEncryptionAlgorithms ENC_KEY_ALG = KeyEncryptionAlgorithms.ECDH_ES_A128KW;

    static final String AUTH_RESP_FILE = "authz-res.txt";

    KeyPair authorizationKey;
    KeyPair encryptionKey;

    String template;
    String docgenDirectory;

    int outerCount = 0;
    int innerCount = 0;

    static class TOCEntry {
        String name;
        String rawName;
        String id;
        String rawId;
        boolean indent;
    }

    ArrayList<TOCEntry> tocEntries = new ArrayList<>();

    void addTocEntry(String name, String optional) {
        TOCEntry tocEntry = new TOCEntry();
        String prefix;
        int h;
        if (innerCount == 0) {
            prefix = String.valueOf(++outerCount);
            h = 3;
        } else {
            prefix = String.valueOf(outerCount) + "." + String.valueOf(innerCount++);
            h = 5;
            tocEntry.indent = true;
        }
        tocEntry.rawName = name.replace(" ", "&nbsp;");
        tocEntry.name = prefix + ".&nbsp; " + tocEntry.rawName;
        tocEntry.rawId = name.toLowerCase()
                        .replace(' ', '-')
                        .replace("&quot;", "");
        tocEntry.id = prefix + "." + tocEntry.rawId;
        updateTemplate(tocEntry.rawId, 
                       "<h" + h + " id='" + tocEntry.id + "'>" + tocEntry.name + "</h" + h + ">" +
                       (optional == null ? "" : optional));
        tocEntries.add(tocEntry);
    }

    void addTocEntry(String name) {
        addTocEntry(name, null);
    }

    KeyPair getKeyPair(String holder, String jwkFile) {
        JSONObjectReader jwk = JSONParser.parse(IO.readFile(jwkFile));
        jwk.removeProperty(JOSEKeyWords.KID_JSON);
        codeTable(holder + ".jwk", htmlize(jwk.toString()));
        KeyPair keyPair = jwk.getKeyPair();
        codeTable(holder + ".txt", CBORKeyPair.convert(keyPair));
        return keyPair;
    }

    void updateTemplate(String holder, String replacement) {
        String oldTemplate = template;
        template = template.replace("${" + holder + "}", replacement);
        if (oldTemplate.length() == template.length()) {
            throw new RuntimeException("Did not find: " + holder);
        }        
    }

    void replace(TableExecutor executor) {
        addTocEntry(executor.getTitle(),
            (executor.getBeforeText() == null ? "" : executor.getBeforeText()) +
            executor.getTableString() +
            (executor.getAfterText() == null ? "" : executor.getAfterText()));
    }

    String htmlize(String text) {
        return text.replace("&", "&amp;")
                   .replace("\"", "&quot;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace(" ", "&nbsp;")
                   .replace("\n", "<br>");
    }

    void codeTable(String holder, String cleanText) {
        updateTemplate(holder,
            "<div class='webpkifloat'><div class='webpkibox' id='" +
            holder +
            "' style='width:50em'>" +
            cleanText +
            "</div></div>");
    }

    void codeTable(String holder, CBORObject object) {
        codeTable(holder, htmlize(object.toString()));
    }
  
    CBORObject createAuthz() {

        // Create AuthorizationRequest and send it to wallet
        AuthorizationRequestEncoder authorizationRequestEncoder = 
            new AuthorizationRequestEncoder(
                new PaymentRequest(PAYEE_NAME,
                                   AMOUNT,
                                   CYRRENCY,
                                   PAYEE_REFERENCE_ID,
                                   null), 
                new String[]{ALTERNATIVE_NETWORK, SELECTED_NETWORK},
                RECEIPT_URL);
        CBORObject payeeRequest = authorizationRequestEncoder.encode();

        // Wallet decodes request.
        AuthorizationRequestDecoder receivedPayeeRequest =
            new AuthorizationRequestDecoder(payeeRequest);

        // Now create a signed and partiallly encrypted response.
        AuthorizationResponseEncoder authorizationResponseEncoder = 
            new AuthorizationResponseEncoder()
                .setUnencryptedData(
                    new UnencryptedData(receivedPayeeRequest.getPaymentRequest(),
                                        new ProviderInfo(SELECTED_NETWORK, PROVIDER),
                                        LANGUAGE, PAYEE_HOST))
                .setPlatformData(new PlatformData(PLATFORM_NAME, PLATFORM_VERSION))
                .setWalletData(new WalletData(WALLET_NAME, WALLET_VERSION))
                .setAccountId(PAYER_ACCOUNT)
                .setSerialNumber(SERIAL_NUMBER)
                .setOptionalLocation(new Location(LATITUDE, LONGITUDE))
                .setDebugTimeStamp(TIME_STAMP)
                .setDebugResponseEncryption(new ResponseEncryption(ENC_CONTENT_ALG, INSTANCE_KEY))
                .setSignatureParameters(authorizationKey.getPrivate(),
                                        AsymSignatureAlgorithms.ED25519,
                                        authorizationKey.getPublic(), 
                                        null)
                .setEncryptionParameters(encryptionKey.getPublic(), 
                                        ENC_CONTENT_ALG,
                                        ENC_KEY_ALG,
                                        new CBORString("hi!"));
        CBORObject walletResponse = authorizationResponseEncoder.encode();

        System.out.println("Wallet=\n" + authorizationResponseEncoder.getSignedData());

        // Finally, the bank(relying party) decodes the wallet response.
/* 
        walletResponse.getTag().getCOTX().getObject().getMap()
            .get(CBORCryptoConstants.CEF_KEY_ENCRYPTION_LBL).getMap()
            .set(CBORCryptoConstants.CXF_KEY_ID_LBL, new CBORString("h"));
*/
System.out.println(walletResponse.toString());

        AuthorizationResponseDecoder authorizationResponseDecoder =
            new AuthorizationResponseDecoder();
        authorizationResponseDecoder.setEncryptionKeyLocator(
            new CBORAsymKeyDecrypter.KeyLocator() {

            @Override
            public PrivateKey locate(PublicKey optionalPublicKey,
                                     CBORObject optionalKeyId,
                                     KeyEncryptionAlgorithms keyEncryptionAlgorithm,
                                     ContentEncryptionAlgorithms contentEncryptionAlgorithm) {
                return encryptionKey.getPrivate();
            }
            
        }).setCredentialRetrival(new AuthorizationResponseDecoder.CredentialRetrival() {

            @Override
            public PublicKey lookup(PublicKey optionalPublicKey,
                                    CBORObject optionalKeyId,
                                    AsymSignatureAlgorithms algorithm,
                                    AuthorizationResponseDecoder authorizationResponseDecoder) {

                return optionalPublicKey;
            }
            
        }).decode(walletResponse);





        PaymentRequest paymentRequest = new PaymentRequest(PAYEE_NAME,
                                                           AMOUNT,
                                                           CYRRENCY,
                                                           PAYEE_REFERENCE_ID,
                                                           null);
        

        CBORMap providerInfo = new CBORMap()
            .set(NETWORK_ID_LBL, new CBORString(SELECTED_NETWORK))
            .set(PROVIDER_INFO_LBL, new CBORString(PROVIDER));

        CBORMap responseEncryption = new CBORMap()
            .set(ALGORITHM_LBL, new CBORInt(ENC_CONTENT_ALG.getCoseAlgorithmId()))
            .set(INSTANCE_KEY_LBL, new CBORBytes(INSTANCE_KEY));

        CBORTag authorizationRequest = new CBORTag(MessageCommon.AUTHZ_REQUEST_ID,
            new CBORMap()
                .set(PAYMENT_REQUEST_LBL, paymentRequest.mapObject)
                .set(SUPPORTED_NETWORKS_LBL, new CBORArray()
                    .add(new CBORString(ALTERNATIVE_NETWORK))
                    .add(new CBORString(SELECTED_NETWORK)))
                .set(RECEIPT_URL_LBL, new CBORString(RECEIPT_URL)));
        codeTable("authz-req.txt", authorizationRequest);

        // Create a signed authorization response

        CBORMap unencryptedData = new CBORMap()
            .set(PAYMENT_REQUEST_LBL, paymentRequest.mapObject)
            .set(PROVIDER_INFO_LBL, providerInfo)
            .set(LANGUAGE_LBL, new CBORString(LANGUAGE))
            .set(PAYEE_HOST_LBL, new CBORString(PAYEE_HOST));

        CBORArray platformData = new CBORArray()
            .add(new CBORString(PLATFORM_NAME))
            .add(new CBORString(PLATFORM_VERSION));

        CBORArray walletData = new CBORArray()
            .add(new CBORString(WALLET_NAME))
            .add(new CBORString(WALLET_VERSION));
        
        CBORArray location = new CBORArray()
            .add(new CBORFloat(LATITUDE))
            .add(new CBORFloat(LONGITUDE));


        CBORMap signedAuthorization = new CBORAsymKeySigner(authorizationKey.getPrivate())
            .setPublicKey(authorizationKey.getPublic())
            .sign(new CBORMap()
                .set(UNENCRYPTED_DATA_LBL, unencryptedData)
                .set(RESPONSE_ENCRYPTION_LBL, responseEncryption)
                .set(ACCOUNT_ID_LBL, new CBORString(PAYER_ACCOUNT))
                .set(SERIAL_NUMBER_LBL, new CBORString(SERIAL_NUMBER))
                .set(TIME_STAMP_LBL, CBORUtil.createDateTime(TIME_STAMP, false, false))
                .set(PLATFORM_DATA_LBL, platformData)
                .set(LOCATION_LBL, location)
                .set(WALLET_DATA_LBL, walletData)).getMap();

        codeTable("signed-authz.txt", signedAuthorization);

        // Create the actual (encrypted) AuthorizationResponse

        signedAuthorization.remove(UNENCRYPTED_DATA_LBL);

        byte[] cbor = new CBORAsymKeyEncrypter(encryptionKey.getPublic(), 
                                               ENC_KEY_ALG,
                                               ENC_CONTENT_ALG)
            .setCustomDataIntercepter(new CBORCryptoUtils.Intercepter() {
                @Override
                public CBORObject getData() {
                    return unencryptedData;
                }    
            })
            .setPublicKeyOption(true)
            .encrypt(signedAuthorization.encode(), new CBORTag(AUTHZ_RESPONSE_ID, new CBORMap()))
            .encode();
        return CBORDecoder.decode(cbor);
    }

    CBORObject issuerDecrypt(CBORObject authorizationResponse, boolean update) {
        CBORObject unencryptedData[] = new CBORObject[1];

        CBORMap decryptedData = CBORDecoder.decode(new CBORAsymKeyDecrypter(
            new CBORAsymKeyDecrypter.KeyLocator() {

            @Override
            public PrivateKey locate(PublicKey optionalPublicKey,
                                     CBORObject optionalKeyId,
                                     KeyEncryptionAlgorithms keyEncryptionAlgorithm,
                                     ContentEncryptionAlgorithms contentEncryptionAlgorithm) {
                // Simplistic key data base...
                if (!encryptionKey.getPublic().equals(optionalPublicKey)) {
                    throw new CryptoException("pubkey mismatch");
                }
                if (keyEncryptionAlgorithm != ENC_KEY_ALG || 
                    contentEncryptionAlgorithm != ENC_CONTENT_ALG) {
                    throw new CryptoException("alg mismatch");
                }
                return encryptionKey.getPrivate();
            }

        }).setTagPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject object) {
                String id = object.getTag().getCOTX().id;
                if (!id.equals(AUTHZ_RESPONSE_ID)) {
                    throw new CryptoException("Unknown authzObjectId:" + id);
                }
            }
    
        }).setCustomDataPolicy(CBORCryptoUtils.POLICY.MANDATORY, new CBORCryptoUtils.Collector() {

            @Override
            public void foundData(CBORObject customData) {
                // Creative reuse of label 0 saves 2 bytes.
                unencryptedData[0] = customData;
            }
                                
        }).decrypt(authorizationResponse)).getMap();
        if (update) {
            codeTable("unencrypted-data.txt", unencryptedData[0]);
        }

        // Restore signed message

        if (update) {
            codeTable("restored.txt", decryptedData);
        }

        // It helps having a potent CBOR implementation...
        
        return new CBORMap().set(UNENCRYPTED_DATA_LBL, 
                                 unencryptedData[0]).merge(decryptedData);
    }

    CBORObject verifyAuthz(CBORObject authorizationResponse, boolean update) {

        // Now, decode/decrypt/verify AuthorizationResponse
        // Note: this is performed by the Issuer!

        // We want to 1) enforce public key 2) check key for trust after validation
        PublicKey[] suppliedPublicKey = new PublicKey[1];
        CBORObject retVal = new CBORAsymKeyValidator(new CBORAsymKeyValidator.KeyLocator() {

            @Override
            public PublicKey locate(PublicKey optionalPublicKey, 
                                    CBORObject optionalKeyId, 
                                    AsymSignatureAlgorithms asymSignatureAlgorithm) {
                if (optionalPublicKey == null) {
                    throw new CryptoException("Missing public key");
                }
                if (asymSignatureAlgorithm != AsymSignatureAlgorithms.ED25519) {
                    throw new CryptoException("Invalid algorithm: " + asymSignatureAlgorithm);
                }
                suppliedPublicKey[0] = optionalPublicKey;
                return optionalPublicKey;
            }

        })
        .validate(issuerDecrypt(authorizationResponse, update));
        if (!suppliedPublicKey[0].equals(authorizationKey.getPublic())) {
            throw new CryptoException("Unknown public key");
        }
        return retVal;
    }

    CreateDocument(String templateFileName, 
                   String documentFileName,
                   String docgenDir,
                   String authKeyFile,
                   String encKeyFile) {
        docgenDirectory = docgenDir + File.separator;
        template = UTF8.decode(IO.readFile(docgenDirectory + templateFileName));
        authorizationKey = getKeyPair("authorization-key", authKeyFile);
        encryptionKey = getKeyPair("encryption-key", encKeyFile);

        addTocEntry("Introduction");
        addTocEntry("Detailed Operation");
 
        innerCount = 1;
        addTocEntry("Sequence Diagram");
        addTocEntry("Wallet Initiation");
        addTocEntry("Wallet Request UI");
        addTocEntry("Payer Authorization");
        addTocEntry("Payee Processing");
        addTocEntry("Calling the Payment Network");
        addTocEntry("Wallet Termination");
 
        innerCount = 0;
        addTocEntry("Message Reference");
  
        innerCount = 1;
        replace(new AuthorizationRequestDecoder());
        replace(new PaymentRequest());
        replace(new AuthorizationResponseDecoder());
        replace(new KeyEncryption());
        replace(new UnencryptedData());
        replace(new ProviderInfo());
        replace(new ResponseEncryption());
        replace(new SignedAuthorization());

        innerCount = 0;
        addTocEntry("Credential Database");
        updateTemplate("credential-database-entry", 
                       new CredentialDatabaseEntry().getHtml());
        addTocEntry("Credential Enrollment");
        addTocEntry("Authorization Processing");

        innerCount = 1;
        addTocEntry("Decryption");
        addTocEntry("Signature Validation");

        innerCount = 0;
        addTocEntry("Non-direct Payments (NDP)");
        innerCount = 1;
        addTocEntry("NDP Objects");
        addTocEntry("Gas Station Payments");
        updateTemplate("gas-station-payments-profile", 
                       new GasStationPaymentsProfile().getHtml());
        innerCount = 0;
        addTocEntry("Algorithm Support");
        addTocEntry("Security Considerations");
        addTocEntry("Test Vectors");
        addTocEntry("Version");

        CBORObject authz = createAuthz();

/* test verifying that the unencrypted data is protected by AEAD
        authz.getTag().getTaggedObject().getArray().get(1).getMap()
            .get(org.webpki.cbor.CBORCryptoConstants.CUSTOM_DATA_LABEL).getMap()
            .get(PAYMENT_REQUEST_LABEL).getMap()
            .remove(ACCOUNT_ID_LABEL);
*/
        // To avoid updating index.html each time we run the doc builder
        // we keep a reference to a previous build.
        String refFile = docgenDirectory + AUTH_RESP_FILE;
        try {
            CBORObject refAuthz = CBORDiagnosticNotation.convert(UTF8.decode(IO.readFile(refFile)));
            if (verifyAuthz(authz, true).equals(verifyAuthz(refAuthz, false))) {
                authz = refAuthz;
            } else {
                throw new IOException("changed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            IO.writeFile(refFile, authz.toString());
            System.out.println("*** WROTE ***=" + e.getMessage());
        }
        codeTable(AUTH_RESP_FILE, authz);

        // Fill in external links
        for (ExternalLinks link : ExternalLinks.values()) {
            template = template.replace(link.getHolder(), link.getHtml());
        }

        StringBuilder s = new StringBuilder();
        int length = tocEntries.size();    
        for (int i = 0; i < length; i++) {
            TOCEntry tocEntry = tocEntries.get(i);
            boolean next = tocEntries.get((i < length - 1) ? i + 1 : i).indent;
            String image = "empty.svg' style='height:1em;margin-right:1em";
            if (next && !tocEntry.indent) {
              image = "closed.svg' onclick='tocSwitch(this)' style='height:1em;margin-right:1em;cursor:pointer";
            }
            template = template.replace("${href." + tocEntry.rawId + "}", 
                                        "<a href='#" + tocEntry.id +
                                            "'>" + 
                                            tocEntry.rawName + "</a>");
            s.append("<div style='padding: 0 0 0.4em ")
             .append(tocEntry.indent ? 4 : 2)
             .append("em'><img alt='n/a' src='")                   
             .append(image)
             .append("'><a href='#")
             .append(tocEntry.id)
             .append("'>")
             .append(tocEntry.name)
             .append("</a></div>");
            if (next && !tocEntry.indent) {
                s.append("<div style='display:none'>");
            } else if (!next && tocEntry.indent) {
                s.append("</div>");                
            }
            s.append('\n');
        }
        updateTemplate("toc", s.toString());
        
        int macroPosition = template.indexOf("${");
        if (macroPosition > 0) {
            throw new RuntimeException("unresolved macro: " + 
                template.substring(macroPosition, macroPosition + 20));
        }
 
        IO.writeFile(documentFileName, template);
    }
  
    public static void main(String[] args) {
        new CreateDocument(args[0], args[1], args[2], args[3], args[4]);
    }
}
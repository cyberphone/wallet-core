package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;
import static org.webpki.wallet_core.WalletConstants.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import java.time.OffsetDateTime;

import java.util.ArrayList;

import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORAsymKeyValidator;
import org.webpki.cbor.CBORDiagnosticNotation;
import org.webpki.cbor.CBORKeyPair;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;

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
import org.webpki.wallet_core.AuthorizationResponseDecoder.CredentialRetrival;

public class CreateDocument {

    static final String SELECTED_NETWORK = "https://banknet2.org"; 

    static final String ALTERNATIVE_NETWORK = "https://cardnetwork.com";

    static final String PAYEE_HOST = "spaceshop.com";

    static final OffsetDateTime TIME_STAMP = OffsetDateTime.parse("2026-12-03T13:29:02+01:00");

    static final String PAYER_ACCOUNT = "FR7630002111110020050014382";

    static final String SERIAL_NUMBER = "010049255";

    static final String PAYEE_NAME = "Space Shop";
    static final String AMOUNT = "600.00";
    static final String CYRRENCY = "EUR";
    static final String PAYEE_REFERENCE_ID = "20261203.00079";

    static final String LANGUAGE = "en";

    static final String DEVICE_NAME = "Google Pixel";
    static final String DEVICE_VERSION = "10";

    static final String PLATFORM_NAME = "Android";
    static final String PLATFORM_VERSION = "17";

    static final String PROVIDER = "mybank.com";

    static final String WALLET_NAME = "Saturn";
    static final String WALLET_VERSION = "1.0.0";

    static final double LATITUDE = 38.88820;
    static final double LONGITUDE = -77.01988;

    static final String CUSTOM_OBJECT = "found a credential";

    static String putAttribute(Class<?> clazz, String attribute) {
        return "<a href='#" + clazz.getSimpleName().toLowerCase() + "." 
        + attribute.toLowerCase() + "'>" + attribute + "</a>";
    }

    static String copyCredentialDatabaseAttribute(String attribute) {
        return "Copy of the " + putAttribute(CredentialDatabase.class, attribute) +
        " attribute of the selected payment credential in " +
        "the ${href.credential-database}.";
    }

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
    String sampleDirectory;
    String updateJavaDoc;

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

    // Generating sample data using the actual API.

    CBORObject createAuthz() {

        //==============================================================//
        // Merchant creates AuthorizationRequest and sends it to wallet //
        //==============================================================//
        AuthorizationRequestEncoder authorizationRequestEncoder = 
            new AuthorizationRequestEncoder(
                new PaymentRequest(PAYEE_NAME,
                                   AMOUNT,
                                   CYRRENCY,
                                   PAYEE_REFERENCE_ID,
                                   null), 
                new String[]{ALTERNATIVE_NETWORK, SELECTED_NETWORK},
                new String[]{AUTHZ_RESPONSE_ID},
                RECEIPT_URL);
        CBORObject authorizationRequest = authorizationRequestEncoder.encode();

        codeTable("authz-req.txt", authorizationRequest);

        //=======================================================//
        // Wallet decodes request and returns it to the Merchant //
        //=======================================================//
        AuthorizationRequestDecoder receivedPayeeRequest =
            new AuthorizationRequestDecoder(authorizationRequest);
        AuthorizationResponseEncoder authorizationResponseEncoder = 
            new AuthorizationResponseEncoder()
                .setUnencryptedData(
                    new UnencryptedData(receivedPayeeRequest.getPaymentRequest(),
                                        new ProviderInfo(SELECTED_NETWORK, PROVIDER),
                                        LANGUAGE, PAYEE_HOST))
                .setDeviceData(new DeviceData(DEVICE_NAME, DEVICE_VERSION))
                .setPlatformData(new PlatformData(PLATFORM_NAME, PLATFORM_VERSION))
                .setWalletData(new WalletData(WALLET_NAME, WALLET_VERSION))
                .setAccountId(PAYER_ACCOUNT)
                .setSerialNumber(SERIAL_NUMBER)
                .setLocation(new Location(LATITUDE, LONGITUDE))
                .setDebugTimeStamp(TIME_STAMP)
                .setDebugResponseEncryption(new ResponseEncryption(ENC_CONTENT_ALG, INSTANCE_KEY))
                .setSignatureParameters(authorizationKey.getPrivate(),
                                        AsymSignatureAlgorithms.ED25519,
                                        authorizationKey.getPublic(), 
                                        null)
                .setEncryptionParameters(encryptionKey.getPublic(), 
                                        ENC_CONTENT_ALG,
                                        ENC_KEY_ALG,
                                        null);
        return authorizationResponseEncoder.encode();

    }

    //==============================================================//
    // Finally, the bank(relying party) decodes the wallet response //
    //==============================================================//
    CBORObject issuerDecrypt(CBORObject authorizationResponse, boolean update) {

        AuthorizationResponseDecoder authorizationResponseDecoder =
            new AuthorizationResponseDecoder();
        CBORMap authorizationSignature = authorizationResponseDecoder.setDecryptionKeyLocator(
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
            
        }).decode(authorizationResponse);

        if (update) {
            codeTable("signed-authz.txt", authorizationSignature);
            CBORMap copy = authorizationSignature.clone().getMap();
            codeTable("unencrypted-data.txt", copy.remove(UNENCRYPTED_DATA_LBL));
            codeTable("restored.txt", copy);
        }

        return authorizationSignature;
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

    void updateJavaInternalLinks(Class<?> clazz)  {
//        System.out.println(clazz.getSimpleName());
        for (Field field : clazz.getDeclaredFields()) {
//            System.out.println(field.getModifiers());
            if (field.getModifiers() == 24 || field.getModifiers() == 25) {
//                System.out.println(field.getName());
                try {
//                    System.out.println((String)(field.get(null)));
                    String test = "${" + clazz.getSimpleName() +
                        "." + field.getName() + "}";
                    while (true) {
                        int start = template.indexOf(test);
                        if (start < 0) break;
                        String name = (String) field.get(null);
//                        System.out.println(template.substring(start, start + test.length()));
                        template = template.substring(0, start) + 
                            "<a href='../../../../doc/index.html#" + 
                            clazz.getSimpleName().toLowerCase() +
                            "." + name.toLowerCase() + "'><code>" + 
                            name + "</code></a>" + template.substring(start + test.length());

                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } 
    }
    
    void updateTableLinks(Class<?> clazz)  {
//        System.out.println(clazz.getSimpleName());
        for (Field field : clazz.getDeclaredFields()) {
//            System.out.println(field.getModifiers());
            if (field.getModifiers() == 24 || field.getModifiers() == 25) {
//                System.out.println(field.getName());
                try {
//                    System.out.println((String)(field.get(null)));
                    String test = "${" + clazz.getSimpleName() +
                        "." + field.getName() + "}";
                    while (true) {
                        int start = template.indexOf(test);
                        if (start < 0) break;
                        String name = (String) field.get(null);
//                        System.out.println(template.substring(start, start + test.length()));
                        template = template.substring(0, start) + 
                            "<a href='#" + 
                            clazz.getSimpleName().toLowerCase() +
                            "." + name.toLowerCase() + "'>" + 
                            name + "</a>" + template.substring(start + test.length());

                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } 
    }

    void javaDocReference(Class<?> clazz) {
        String name = clazz.getSimpleName();
        String test = "${" + name + "}";
        int start = template.indexOf(test);
        if (start < 0) {
            throw new RuntimeException("Not found: " + test);
        }
        template = template.substring(0, start) + 
                    "<a href='../javadoc/org/webpki/wallet_core/" + 
                    name + ".html'>" + name + "</a>" +
                    template.substring(start + test.length());
    }

    void updateJavaTOCLinks(Class<?> clazz) {
        updateJavaTOCLinks(clazz, null);
    }

    void updateJavaTOCLinks(Class<?> primary, Class<?> secondary) {
        String documentFileName = updateJavaDoc + primary.getSimpleName();
        if (secondary != null) {
            documentFileName += "." + secondary.getSimpleName();
        }
        documentFileName += ".html";
        template = UTF8.decode(IO.readFile(documentFileName));
        for (TOCEntry tocEntry : tocEntries) {
    //        System.out.println(tocEntry.id + " " + tocEntry.rawId + " " + tocEntry.name);
            String test = "${" + tocEntry.rawId + "}";
            while (true) {
                int start = template.indexOf(test);
                if (start < 0) break;
                template = template.substring(0, start) + 
                           "<a href='../../../../doc/index.html#" + 
                           tocEntry.id + "'><code>" + 
                           tocEntry.name.replace("&nbsp; ", "&nbsp;") + "</code></a>" +
                           template.substring(start + test.length());
            }
        }
        updateJavaInternalLinks(CredentialDatabase.class);
        updateJavaInternalLinks(SignedAuthorization.class);
        updateJavaInternalLinks(PaymentRequest.class);
        updateJavaInternalLinks(AuthorizationRequestDecoder.class);
        updateJavaInternalLinks(UnencryptedData.class);
        updateJavaInternalLinks(KeyEncryption.class);

        checkForMissingMacros();

        IO.writeFile(documentFileName, template);    
    }

    void insertSampleCode(Class<?> clazz, String subDirectory) {
        String sampleCode = "<div style='margin:1em 0 0.6em 0'>Sample code " +
                            " residing in file <code>generate/" + subDirectory +
                            "/Sample.java</code>:</div>" +
                            "<div class='webpkifloat'><div class='webpkibox' style='width:65em'>" + 
                          htmlize(UTF8.decode(IO.readFile(sampleDirectory + 
                                                          subDirectory + 
                                                          File.separator + 
                                                          "Sample.java"))) +
                          "</div></div>";
        
        String javaDocFile = updateJavaDoc + clazz.getSimpleName() + ".html";
        template = UTF8.decode(IO.readFile(javaDocFile));
        IO.writeFile(javaDocFile, template.replace("<div>@Sample@</div>", sampleCode));
    }

    void checkForMissingMacros() {
        int start = template.indexOf("${");
        if (start > 0) {
            int end = template.indexOf("}", start);
            if (end < 0 || end - start > 70) {
                end = start + 50;
                if (end >= template.length()) {
                    end = template.length() - 1;
                }
            }
            throw new RuntimeException("unresolved macro: " + 
                template.substring(start, end + 1));
        }
    }

    CreateDocument(String demoDir, 
                   String documentFileName,
                   String docgenDir,
                   String authKeyFile,
                   String encKeyFile,
                   String jovadoc) {
        updateJavaDoc = jovadoc + File.separator;
        docgenDirectory = docgenDir + File.separator;
        sampleDirectory = demoDir + File.separator;
        template = UTF8.decode(IO.readFile(docgenDirectory + "document-template.html"));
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
        replace(new SignatureContainer());

        innerCount = 0;
        replace(new CredentialDatabase());
        innerCount = 1;
        replace(new CredentialSelection());
        innerCount = 0;

        addTocEntry("Enrollment");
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

        javaDocReference(AuthorizationRequestEncoder.class);
        javaDocReference(AuthorizationRequestDecoder.class);
        javaDocReference(AuthorizationResponseEncoder.class);
        javaDocReference(AuthorizationResponseDecoder.class);
 //       javaDocReference(UnencryptedData.class);

        updateTableLinks(UnencryptedData.class);
        updateTableLinks(SignedAuthorization.class);
        updateTableLinks(ProviderInfo.class);
        updateTableLinks(AuthorizationRequestDecoder.class);
        updateTableLinks(SignatureContainer.class);
        updateTableLinks(KeyEncryption.class);

        updateTemplate("toc", s.toString());

        checkForMissingMacros();
 
        IO.writeFile(documentFileName, template);

        updateJavaTOCLinks(AuthorizationResponseEncoder.class);
        updateJavaTOCLinks(AuthorizationResponseDecoder.class);
        updateJavaTOCLinks(PaymentRequest.class);
        updateJavaTOCLinks(AuthorizationRequestEncoder.class);
        updateJavaTOCLinks(AuthorizationRequestDecoder.class);
        updateJavaTOCLinks(AuthorizationResponseDecoder.class, CredentialRetrival.class);
        updateJavaTOCLinks(UnencryptedData.class);
        updateJavaTOCLinks(Location.class);
        updateJavaTOCLinks(PlatformData.class);
        updateJavaTOCLinks(ProviderInfo.class);
        updateJavaTOCLinks(ResponseEncryption.class);

        insertSampleCode(AuthorizationRequestEncoder.class, "request_encode");
        insertSampleCode(AuthorizationResponseEncoder.class, "response_encode");
        insertSampleCode(AuthorizationRequestDecoder.class, "request_decode");
        insertSampleCode(AuthorizationResponseDecoder.class, "response_decode");
    }
  
    public static void main(String[] args) {
        new CreateDocument(args[0], args[1], args[2], args[3], args[4], args[5]);
    }
}
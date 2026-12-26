package org.webpki.wallet_core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import static org.webpki.wallet_core.MessageCommon.*;

import java.io.File;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import java.time.OffsetDateTime;

import java.util.Locale;

import org.junit.BeforeClass;
import org.junit.Test;

import org.webpki.json.JSONObjectReader;
import org.webpki.json.JSONParser;

import org.webpki.util.IO;

import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORDiagnosticNotation;
import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

public class TestWallet {
    static String baseKey;
    static KeyPair p256;
    static KeyPair p256_2;
    static KeyPair p521;
    static KeyPair x448;
    static KeyPair x25519;
    static KeyPair ed448;
    static KeyPair ed25519;
    static CBORObject keyIdP256;
    static CBORObject keyId;

    static CBORObject encodedAuthorization;

    static KeyPair readJwk(String keyType) throws Exception {
        JSONObjectReader jwkPlus = JSONParser.parse(
                IO.readFile(baseKey + keyType + "privatekey.jwk"));
        // Note: The built-in JWK decoder does not accept "kid" since
        // it doesn't have a meaning in CSF or JEF. 
        keyId = new CBORString(jwkPlus.getString("kid"));
        jwkPlus.removeProperty("kid");
        return jwkPlus.getKeyPair();
    }

    @BeforeClass
    public static void openFile() throws Exception {
        Locale.setDefault(Locale.FRANCE);  // Should create HUGE problems :-)
        baseKey = System.clearProperty("test.keys") + File.separator;
        p256 = readJwk("p256");
        keyIdP256 = keyId;
        p256_2 = readJwk("p256-2");
        p521 = readJwk("p521");
        x448 = readJwk("x448");
        x25519 = readJwk("x25519");
        ed448 = readJwk("ed448");
        ed25519 = readJwk("ed25519");
    }

    void checkException(Exception e, String format, Object... args) {
        assertFalse("Format==null", format == null);
        String m = e.getMessage();
        String full = m;
        String compareMessage;
        if (args.length > 0) {
            compareMessage = String.format(format, args);
        } else {
            compareMessage = format;
            int i = compareMessage.indexOf('%');
            if (i > 0) {
                compareMessage = compareMessage.substring(0, i);
            }
        }
        if (compareMessage.length() < m.length()) {
            m = m.substring(0, compareMessage.length());
        }
        if (!m.equals(compareMessage)) {
            fail("Exception: " + full + "\ncompare: " + compareMessage);
        }
    }

    void badPaymentRequest(String amount) {
        try {
            new PaymentRequest("shop", amount, "USD", "656567", null);
            fail("Should not");
        } catch (Exception e) {
            checkException(e, ERROR_STRING_BAD_PATTERN, 
                           amount, AMOUNT_PATTERN.toString());
        }
    }

    @Test 
    public void paymentRequestTest() {
        badPaymentRequest("");
        badPaymentRequest(" 0.00");
        badPaymentRequest("01.00");
        badPaymentRequest("1.0");
        badPaymentRequest("1.000");
        badPaymentRequest("0");
    }

    @Test
    public void createRequest() {

    }

    void decodeRequest(String cborText, String failTextOrNull) {
        try {
            CBORObject cborObject = CBORDiagnosticNotation.convert(cborText);
            AuthorizationRequestDecoder authzReq = new AuthorizationRequestDecoder(cborObject);
            assertTrue("Dec/Enc", cborObject.equals(new AuthorizationRequestEncoder(
                authzReq.getPaymentRequest(),
                authzReq.getPaymentNetworks(),
                authzReq.getAuthzMethods(),
                authzReq.getOptionalReceiptUrl()).encode()));
            assertTrue("Must not", failTextOrNull == null);
        } catch (Exception e) {
            checkException(e, failTextOrNull);
        }
    }

    @Test
    public void decodeAuthorizationRequestTest() {
        decodeRequest("""
            1010(["https://cyberphone.github.io/wallet-core/areq/v1", {
              1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261203.00079"
              },
              2: ["https://cardnetwork.com", "https://banknet2.org"],
              3: ["https://cyberphone.github.io/wallet-core/ares/v1"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, null);

       decodeRequest("""
            1010(["https://cyberphone.github.io/wallet-core/areq/v1", {
              1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261203.00079"
              },
              2: [],                      # No payment methods
              3: ["https://cyberphone.github.io/wallet-core/ares/v1"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, "Array size out of range: 0");

        decodeRequest("""
            1010(["https://cyberphone.github.io/wallet-core/areq/v1", {
              1: {
                1: "Space Shop ",      # Trailing space
                2: "600.00",
                3: "EUR",
                4: "20261203.00079"
              },
              2: ["https://cardnetwork.com", "https://banknet2.org"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, "String \"Space Shop \" does not match");

        decodeRequest("""
            1010(["https://cyberphone.github.io/wallet-core/areq/v1", {
              1: {
                1: "Space Shop",
#                2: "600.00",
                3: "EUR",
                4: "20261203.00079"
              },
              2: ["https://cardnetwork.com", "https://banknet2.org"],
              3: ["https://cyberphone.github.io/wallet-core/ares/v1"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, "Missing key: 2");

        decodeRequest("""
            1010(["https://cyberpho", {
              1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261203.00079"
              },
              2: ["https://cardnetwork.com", "https://banknet2.org"],
              3: ["https://cyberphone.github.io/wallet-core/ares/v1"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, ERROR_UNKNOWN_REQUEST_TYPE);

        decodeRequest("""
            1010(["https://cyberphone.github.io/wallet-core/areq/v1", {
              1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261203.00079",
                5: "here there should be an NDP"
              },
              2: ["https://cardnetwork.com", "https://banknet2.org"],
              3: ["https://cyberphone.github.io/wallet-core/ares/v1"],
              4: "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ"
            }])
            """, "Is type: CBORString, requested: CBORTag");
    }

    void decodeUnencrypted(String cborText, String failTextOrNull) {
        CBORObject cborObject = CBORDiagnosticNotation.convert(cborText);
        try {
            UnencryptedData unenc = new UnencryptedData(cborObject);
            unenc = new UnencryptedData(unenc.paymentRequest,
                                        unenc.providerInfo,
                                        unenc.language,
                                        unenc.payeeHost);
            assertTrue("Uenc=", cborObject.equals(unenc.mapObject));
        } catch (Exception e) {
            checkException(e, failTextOrNull);
        }
    }

    @Test
    public void decodeUnencryptedDataTest() {
        decodeUnencrypted("""
        {
            1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261128.00079"
            },
            2: {
                1: "https://banknet2.org",
                2: "mybank.com"
            },
            3: "en",
            4: "spaceshop.com"
        }
        """, null);

        decodeUnencrypted("""
        {
            1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261128.00079"
            },
            2: {
                1: "https://banknet2.org",
                2: "mybank.com"
            },
            3: "EN",                   # Lowercase please
            4: "spaceshop.com"
        }
        """, "String \"EN\" does not match");

        decodeUnencrypted("""
        {
            1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261128.00079"
            },
            2: {
                1: "https://banknet2.org",
                2: "mybank.com"
            },
            3: "en",
            4: " spaceshop.com"        # Leading space
        }
        """, "String \" spaceshop.com\" does not match");

       decodeUnencrypted("""
        {
            1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261128.00079"
            },
            2: {
                1: "https://banknet2.org",
                2: "mybank.com"
            },
            3: "en",
            4: "spaceshop.com",
            5 : "oh no!"               # Extra element
        }
        """, "Map key 5 with argument CBORString");

        decodeUnencrypted("""
        {
            1: {
                1: "Space Shop",
                2: "600.00",
                3: "EUR",
                4: "20261128.00079"
            },
            2: {
        #       1: "https://banknet2.org",
                2: "mybank.com"
            },
            3: "en",
            4: "spaceshop.com"
        }
        """, "Missing key: 1");
    }

     AuthorizationResponseEncoder oneResponeEncode(
        OffsetDateTime optionalTimeStamp,
        Double latitude, Double longitude,
        ResponseEncryption responseEncryption,
        boolean wantwalletData
    ) {
        AuthorizationResponseEncoder authorizationResponseEncoder =
            new AuthorizationResponseEncoder()
                .setSignatureParameters(ed25519.getPrivate(),
                                        AsymSignatureAlgorithms.ED25519,
                                        ed25519.getPublic(),
                                        null)
                .setUnencryptedData(
                    new UnencryptedData(new PaymentRequest(
                        CreateDocument.PAYEE_NAME,
                        CreateDocument.AMOUNT,
                        CreateDocument.CYRRENCY,
                        CreateDocument.PAYEE_REFERENCE_ID,
                        null),
                    new ProviderInfo(CreateDocument.SELECTED_NETWORK, CreateDocument.PROVIDER),
                    CreateDocument.LANGUAGE,
                    CreateDocument.PAYEE_HOST))
                .setDeviceData(new DeviceData(CreateDocument.DEVICE_NAME,
                                              CreateDocument.DEVICE_VERSION))
                .setPlatformData(new PlatformData(CreateDocument.PLATFORM_NAME,
                                                  CreateDocument.PLATFORM_VERSION))
                .setEncryptionParameters(p256.getPublic(), 
                                        CreateDocument.ENC_CONTENT_ALG, 
                                        CreateDocument.ENC_KEY_ALG, null)
                .setSerialNumber(CreateDocument.SERIAL_NUMBER)
                .setAccountId(CreateDocument.PAYER_ACCOUNT);

            if (optionalTimeStamp != null) {
                authorizationResponseEncoder.setDebugTimeStamp(optionalTimeStamp);
            }

            if (latitude != null) {
                authorizationResponseEncoder.setLocation(
                    new Location(CreateDocument.LATITUDE, CreateDocument.LONGITUDE));
            }

            if (responseEncryption != null) {
                authorizationResponseEncoder.setDebugResponseEncryption(responseEncryption);
            }

            if (wantwalletData) {
                authorizationResponseEncoder.setWalletData(
                    new WalletData(CreateDocument.WALLET_NAME, CreateDocument.WALLET_VERSION));
            }

        
        encodedAuthorization = authorizationResponseEncoder.encode();

        AuthorizationResponseDecoder authorizationResponseDecoder =
            new AuthorizationResponseDecoder().setDecryptionKeyLocator(
                        new CBORAsymKeyDecrypter.KeyLocator() {

            @Override
            public PrivateKey locate(PublicKey optionalPublicKey,
                                     CBORObject optionalKeyId,
                                     KeyEncryptionAlgorithms keyEncryptionAlgorithm,
                                     ContentEncryptionAlgorithms contentEncryptionAlgorithm) {
                // Simplistic issuer encryption key data base...
                if (keyEncryptionAlgorithm != CreateDocument.ENC_KEY_ALG || 
                    contentEncryptionAlgorithm != CreateDocument.ENC_CONTENT_ALG) {
                    walletError("alg mismatch");
                }
                if (optionalPublicKey == null) {
                    if (optionalKeyId == null) {
                        walletError("Missing \"PublicKey\" and \"KeyId\"");
                    }
                } else if (!p256.getPublic().equals(optionalPublicKey)) {
                    walletError("pubkey mismatch");
                }
                return p256.getPrivate();
            }

        }).setCredentialRetrival(new AuthorizationResponseDecoder.CredentialRetrival() {

            @Override
            public PublicKey lookup(PublicKey optionalPublicKey, 
                                    CBORObject optionalKeyId, 
                                    AsymSignatureAlgorithms algorithm,
                                    AuthorizationResponseDecoder authorizationResponseDecoder) {
                // Simplistic user key data base...
                if (optionalPublicKey == null) {
                    if (optionalKeyId == null) {
                        walletError("Missing \"PublicKey\" and \"KeyId\"");
                    }
                } else if (!ed25519.getPublic().equals(optionalPublicKey)) {
                    walletError("pubkey mismatch");
                }
                assertTrue("sn-check", 
                           authorizationResponseDecoder.getSerialNumber().equals(
                               CreateDocument.SERIAL_NUMBER));
                authorizationResponseDecoder.setCustomObject(CreateDocument.CUSTOM_OBJECT);
                return ed25519.getPublic();
            }

        });

        CBORMap signedData = authorizationResponseDecoder.decode(encodedAuthorization);

        assertTrue("roundtrip", 
                   authorizationResponseDecoder.getCustomObject().equals(
                       CreateDocument.CUSTOM_OBJECT));

        assertTrue("equal", authorizationResponseEncoder.getSignedAuthorization().equals(signedData));       

        return authorizationResponseEncoder;
    }

    @Test 
    public void encodeResponseTest() {
        ResponseEncryption responseEncryption = 
            new ResponseEncryption(CreateDocument.ENC_CONTENT_ALG, CreateDocument.INSTANCE_KEY);
        System.out.println(oneResponeEncode(
            CreateDocument.TIME_STAMP,
            CreateDocument.LATITUDE, CreateDocument.LONGITUDE,
            responseEncryption,
            true   
        ).getSignedAuthorization().toString() + "\n\n" + encodedAuthorization.toString());

        oneResponeEncode(
            null,
            CreateDocument.LATITUDE, CreateDocument.LONGITUDE,
            null,
            true        
        );

        oneResponeEncode(
            CreateDocument.TIME_STAMP,
            null, null,
            responseEncryption,
            true       
        );

        try {
            oneResponeEncode(
                CreateDocument.TIME_STAMP,
                CreateDocument.LATITUDE, CreateDocument.LONGITUDE,
                responseEncryption,
                false      
            );
            fail("wallet");
        } catch (Exception e) {
            checkException(e, ERROR_MISSING_CALL, "setWalletData");
        }

        try {
            oneResponeEncode(
                CreateDocument.TIME_STAMP,
                CreateDocument.LATITUDE, CreateDocument.LONGITUDE,
                responseEncryption,
                true      
            ).encode();
            fail("wallet");
        } catch (Exception e) {
            checkException(e, ERROR_MULTIPLE_CALLS, "encode");
        }
    }
}

package response_encode;

import java.security.KeyPair;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORKeyPair;
import org.webpki.cbor.CBORDiagnosticNotation;

import org.webpki.wallet_core.AuthorizationRequestDecoder;
import org.webpki.wallet_core.AuthorizationResponseEncoder;
import org.webpki.wallet_core.DeviceData;
import org.webpki.wallet_core.PlatformData;
import org.webpki.wallet_core.ProviderInfo;
import org.webpki.wallet_core.UnencryptedData;
import org.webpki.wallet_core.WalletData;

public class Sample {

    static final KeyPair AUTHZ_KEYS = CBORKeyPair.convert(CBORDiagnosticNotation.convert("""
        {
          1: 1,
          -1: 6,
          -2: h'fe49acf5b92b6e923594f2e83368f680ac924be93cf533aecaf802e37757f8c9',
          -4: h'd1f96bfba6d7b38e7d7fdab002adb466cdcd8b34c62041f9feb4c3168ba6155e'
        }"""));

    static final KeyPair ENC_KEYS = CBORKeyPair.convert(CBORDiagnosticNotation.convert("""
        {
          1: 2,
          -1: 1,
          -2: h'e812b1a6dcbc708f9ec43cc2921fa0a14e9d5eadcc6dc63471dd4b680c6236b5',
          -3: h'9826dcbd4ce6e388f72edd9be413f2425a10f75b5fd83d95fa0cde53159a51d8',
          -4: h'e97c4c15785c613e5037dc394c88366922ac6dc8fea63e019d990aed93ade01f'
        }"""));

    static final CBORObject MERCHANT_REQUEST = CBORDiagnosticNotation.convert("""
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
        }])""");

    public static void main(String[] args) {
        // This is what the Wallet would typically do.

        // 1. Decode the request:
        var authReq = new AuthorizationRequestDecoder(MERCHANT_REQUEST);

        // 2. Use the request data for:
        // - Displaying in the UI
        // - Enabling credential selection
        // Not shown here.

        // 3. User (Payer) authorizes the displayed transaction request.
        // Not shown here.

        // 4. After authorization by the user, create the actual
        // authorization response object using a "builder" API:
        var encoder = new AuthorizationResponseEncoder()
            .setUnencryptedData(new UnencryptedData(authReq.getPaymentRequest(),
                                new ProviderInfo("https://banknet2.org",
                                                 "mybank.com"), 
                                "en",
                                "spaceshop.com"))
            .setAccountId("FR7630002111110020050014382")
            .setSerialNumber("010049255")
            .setDeviceData(new DeviceData("Google Pixel", "10"))
            .setPlatformData(new PlatformData("Android", "17"))
            .setWalletData(new WalletData("Saturn", "1.0.0"))
            .setSignatureParameters(AUTHZ_KEYS.getPrivate(),
                                    AsymSignatureAlgorithms.ED25519,
                                    AUTHZ_KEYS.getPublic(),
                                    null)
            .setEncryptionParameters(ENC_KEYS.getPublic(),
                                     ContentEncryptionAlgorithms.A256GCM,
                                     KeyEncryptionAlgorithms.ECDH_ES_A256KW,
                                     null);
        var authRes = encoder.encode();

        // 5. Return authorization response to the merchant (Payee).
        System.out.println("Encrypted:\n" + authRes.toString() +
                           "\nSigned:\n" + encoder.getSignedAuthorization().toString());
    }
}

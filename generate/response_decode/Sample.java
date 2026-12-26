package response_decode;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORKeyPair;
import org.webpki.cbor.CBORDiagnosticNotation;

import org.webpki.wallet_core.AuthorizationResponseDecoder;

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

    static final CBORObject RESPONSE = CBORDiagnosticNotation.convert("""
        1010(["https://cyberphone.github.io/wallet-core/ares/v1", {
          0: {
            1: {
              1: "Space Shop",
              2: "600.00",
              3: "EUR",
              4: "20261203.00079"
            },
            2: {
              1: "https://banknet2.org",
              2: "mybank.com"
            },
            3: "en",
            4: "spaceshop.com"
          },
          1: 3,
          2: {
            1: -29,
            4: {
              1: 2,
              -1: 1,
              -2: h'e812b1a6dcbc708f9ec43cc2921fa0a14e9d5eadcc6dc63471dd4b680c6236b5',
              -3: h'9826dcbd4ce6e388f72edd9be413f2425a10f75b5fd83d95fa0cde53159a51d8'
            },
            7: {
              1: 2,
              -1: 1,
              -2: h'fbcbc910246a88880c51239b459d4b5c65dd40b1c505ad9ba739b0153dee8dc1',
              -3: h'10d177bac2dfef267c07037a7c7b803466c0873ae3c0576a014f1989c2ee263a'
            },
            10: h'920430f23b6dd3bbe921ecd4c3645f4bb1501176760afb2b20ceda6e8f891bf1db67edbb9962ceb6'
          },
          8: h'b4615d6ece6708cae8b20fb8e5fc6362',
          9: h'fe8616b935d1fe02b02abc4f',
          10: h'bb29916061510665b184d87f6e575514de31ba0c290d578b30627e4b986f0f2673b3b02dd4423f44662bd5a540188230426125832e8883ac87a4693e37f285a9c7eaf006dd49c0b62bdf2f3aed58134c0092454db7ebd477d708f41f6b9b7f0727aa5675994507e8326ec9d2e90449a6b555d01d574b57c70f60493ff0019dfab2916b623d2c5fb907f6e304f45c742ddb2e7c0a682c5ee138b3625f16e97d4577cb35140d9dac3b984da270e19dfff828ecc6f671ceb7fd23909e9bbb597e4c3ed439290b84246dc876977eaa09207a40e0227cf2bfeb2e6f81553e0a92a65164fcdd89b0d0ebdb43c033bd07b7eb667d30f696514ec3b9ce6c0e77aadd5407ee9b7e24ec17f61aeeca9ac30ec6b549b862fb5439f75901eeb048d75e96b33a'
        }])""");
        
    static final int HYPOTHETICAL_LOCAL_ACCOUNT = 123456789;

    public static void main(String[] args) {
        var authRes = new AuthorizationResponseDecoder()
            .setDecryptionKeyLocator(new CBORAsymKeyDecrypter.KeyLocator() {

                @Override
                public PrivateKey locate(PublicKey optionalEncPublicKey,
                                         CBORObject optionalEncKeyId,
                                         KeyEncryptionAlgorithms encKeyAlg,
                                         ContentEncryptionAlgorithms encContentAlg) {
                    // Simplistic issuer encryption key data base...
                    // In most cases the number of active keys would though be very low.
                    return ENC_KEYS.getPrivate();
                }

            }).setCredentialRetrival(new AuthorizationResponseDecoder.CredentialRetrival() {

                @Override
                public PublicKey lookup(PublicKey optionalAuthzPublicKey, 
                                        CBORObject optionalAuthzKeyId, 
                                        AsymSignatureAlgorithms authzAlg,
                                        AuthorizationResponseDecoder instance) {
/*                  Simplistic user key data base...

                    A possible solution is using "serialNumber" as the
                    primary key in a database table like the following:
            |--------------|------------------|---------------------------------------|
            |     Name     |       Type       |              Comment                  |
            |--------------|------------------|---------------------------------------|
            | serialNumber | int index unique | Used for selecting the other elements |
            | sha256       | blob             | Thumbprint of optionalAuthzPublicKey  |
            | issued       | date             | First permitted usage                 |
            | expires      | date             | Last permitted usage                  |
            | revoked      | date null        | If defined, authorization is denied   |
            | accountId    | varchar          | Like an IBAN or PAN                   |
            | localAccount | int              | Local (actual) account                |
            | user         | int ->           | Pointer to user (owner) table         |
            |--------------|------------------|---------------------------------------|
                    The result of a successful authorization would 
                    typically end with a call like:
*/
                    instance.setCustomObject(Integer.valueOf(HYPOTHETICAL_LOCAL_ACCOUNT));
                    return AUTHZ_KEYS.getPublic();
                }

            });
        var signedAuthz = authRes.decode(RESPONSE);
        System.out.println("Decrypted:\n" + signedAuthz.toString() +
                           "\nAmount:\n" + authRes.getPaymentRequest().getAmount() + 
                           "\nLocalAccount:\n" + (int)authRes.getCustomObject());
    }
}

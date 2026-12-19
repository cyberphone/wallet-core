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
              -2: h'8590573a2b4b1c49db3d539bc92c1279b59bef6c420b81ccafc6b7eec6f259e3',
              -3: h'8998e7e1c67ec60fc5445542a6a7b303588e43e87ecf9f55c29010688876cf39'
            },
            10: h'8ca55451b390633d873a2ca32696a67a9bec4ddbcb4adcd9c3a3394e858546e927b0a4cadc51e2a3'
          },
          8: h'74c918f494a7ff953a88feaebb212923',
          9: h'27839568df32831bb0ad308a',
          10: h'365faf106edb8d50861e744e9d0be70998d88cc820ca3327a5e3f98ef61be26a6f1e3eaf42ef5
        0cd3eddf401442430f0dd9be405528caab2af95eacc0763709e5a1942a52b4594e9605bdda015e9ded695
        172a93f1c387fcb9f1634fd09f642ffd7ddbf9cc5101a275c990c0dbccdec7f96aff23ba97b542ccb05cf
        91690c668368e57cf2607841adb7cf60ab76b1b6a1e2a4e6188b4a4f9e42368b51ce727bd5a73dc6f661f
        9de9ee3db48d5bc0afc89cd8dcaabb8aa6a2849dd924c301c1a8f9e23efcc00833aa3861ab5401f69cabd
        3a60baf053ae7aef25ada5a3d0f3cc7f5116cd3737ee1e0397bdf4b6d7d0b0092c944e8368e936ec4e3d4
        c695acf2f3ff1bfec6f31b2e00c032bd85d9ad'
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

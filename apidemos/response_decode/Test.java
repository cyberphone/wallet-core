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

public class Test {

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
        1010(["https://cyberphone.github.io/saturn/ares/v1", {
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
            -2: h'cf21b64e1e9c9327e3cbafac1ef0f491c6c8acc352e68b9a91a9b4a4233c18f2',
            -3: h'209595c1b4d2eeca5f7d5278f71e76237053fa362b82d7b7a77aebc34f4c43f4'
            },
            10: h'5116fb76f006689d17a21938c349abeeeef85ca82f81ccc4e6db534f1e111d2b4ff7576ece61fe7d'
        },
        8: h'3a7c9006095bb059b71ac9897e36d7a4',
        9: h'9cba32b0ad1863b2c192de5c',
        10: h'89a07811677ba107277b744fde04d40e4ceb20e6c7498c82a467b6e6ba2b5c46fbc48acf3418f85393740
    dae7e93c038f5f3224f3da75736098ba28e57dfd9cd9f5d9da882e745bfbcce025da50675c80403a35a72abf0a93dd4
    f2f87e55824187b7e30e2b265cc332a8c2dac9dece7b3eede8e95f680823c2496c9c98c6cf8c08f84e5d419efb234ae
    0c0eebe622ea5db1d6ae5a59565163e4590847f19af4c6664efae0bd83551401e452ecf36faa99187d428893fa63b5c
    1076ce0e5d9bf6a85ab09904d71a0c3b3c2fb4d1c392e8e2182a3efb873e49f04237307ea30e5e0f0d6f784daea0b8d
    8380db8ce2be9a1189f96bfdc91f77ad28871f1f712624f510c7150f9f38603b513b9d168dd'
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
                    // Simplistic user key data base...

                    // A possible solution would be to use serialNumber as primary key
                    // in a database table like the following:
                    //------------------------------------------------------------------//
                    //     Name     |    Type   |               Comment                 //   
                    //------------------------------------------------------------------//   
                    // serialNumber | int index | Used for selecting the other elemenrs //                                  //
                    // sha256       | blob      | Thumbprint of optionalAuthzPublicKey  //
                    // issued       | date      | When                                  //
                    // expires      | date      | EOL                                   //
                    // revoked      | date null | If defined authorization is denied    //
                    // accountId    | varchar   | Like IBAN or PAN                      //
                    // localAccount | int       | Actual account                        //
                    // user         | int ->    | Pointer to user table                 //
                    //------------------------------------------------------------------//
                    // The result of a successful authorization would typically end with
                    // a call like:
                    instance.setCustomObject(Integer.valueOf(HYPOTHETICAL_LOCAL_ACCOUNT));
                    return AUTHZ_KEYS.getPublic();
                }

            });
        var signedAuthz = authRes.decode(RESPONSE);
        System.out.println("Decrypted:\n" + signedAuthz.toString() +
                           "\nAmount:\n" + authRes.getPaymentRequest().getAmount() + 
                           "\nLocal:\n" + (int)authRes.getCustomObject());
    }
}

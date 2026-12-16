package response_encode;

import java.security.PrivateKey;
import java.security.PublicKey;

import org.webpki.crypto.AsymSignatureAlgorithms;
import org.webpki.crypto.ContentEncryptionAlgorithms;
import org.webpki.crypto.KeyEncryptionAlgorithms;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORAsymKeyDecrypter;
import org.webpki.cbor.CBORDiagnosticNotation;


import org.webpki.wallet_core.AuthorizationResponseDecoder;

public class Verify {

    static int start;
    static String getArgument(String[] args) {
        String arg = args[0];
        start = arg.indexOf(":\n", start);
        if (start < 0) {
            throw new RuntimeException("Position error");
        }
        int end = arg.indexOf(":\n", start += 2) - 2;
        if (end > 0) {
            while (arg.charAt(end) != '\n') {
                end--;
            }
        } else {
            end = arg.length();
        }
        String result = arg.substring(start, end);
//        System.out.println("#" + result + "#");
        start = end;
        return result;
    }

    public static void main(String[] args) {
        var authRes = new AuthorizationResponseDecoder()
            .setDecryptionKeyLocator(new CBORAsymKeyDecrypter.KeyLocator() {

                @Override
                public PrivateKey locate(PublicKey optionalEncPublicKey,
                                         CBORObject optionalEncKeyId,
                                         KeyEncryptionAlgorithms encKeyAlg,
                                         ContentEncryptionAlgorithms encContentAlg) {
                    return Sample.ENC_KEYS.getPrivate();
                }

            }).setCredentialRetrival(new AuthorizationResponseDecoder.CredentialRetrival() {

                @Override
                public PublicKey lookup(PublicKey optionalAuthzPublicKey, 
                                        CBORObject optionalAuthzKeyId, 
                                        AsymSignatureAlgorithms authzAlg,
                                        AuthorizationResponseDecoder instance) {
                    return Sample.AUTHZ_KEYS.getPublic();
                }

            });
        var signedAuthz = authRes.decode(CBORDiagnosticNotation.convert(getArgument(args)));
        if (!CBORDiagnosticNotation.convert(getArgument(args)).equals(signedAuthz)) {
            throw new RuntimeException();
        }
    }
}

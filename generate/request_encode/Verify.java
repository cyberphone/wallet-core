package request_encode;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORDiagnosticNotation;

public class Verify {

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
        if (!CBORDiagnosticNotation.convert(getArgument(args)).equals(MERCHANT_REQUEST)) {
            throw new RuntimeException();
        }
    }
}

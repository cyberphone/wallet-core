package response_decode;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORDiagnosticNotation;

public class Verify {

    static final CBORObject SIGNED_AUTH = CBORDiagnosticNotation.convert("""
        {
          1: {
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
          2: {
            1: 3,
            2: h'7fdd851a3b9d2dafc5f0d00030e22b9343900cd42ede4948568a4a2ee655291a'
          },
          3: "FR7630002111110020050014382",
          4: "010049255",
          5: "2026-12-03T13:29:02+01:00",
          6: ["Google Pixel", "10"],
          7: ["Android", "17"],
          8: ["Saturn", "1.0.0"],
          9: [38.8882, -77.01988],
          simple(99): {
            1: -19,
            4: {
              1: 1,
              -1: 6,
              -2: h'fe49acf5b92b6e923594f2e83368f680ac924be93cf533aecaf802e37757f8c9'
            },
            6: h'1b86be9cde506997b0fe81107c9d5899101663fcbe092e705efacf9c5c0041735eaa5b3476b00c5d2d74489d437c89d2099bd14e23c52e9db1bb3578a8e83902'
          }
        }""");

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
        if (!CBORDiagnosticNotation.convert(getArgument(args)).equals(SIGNED_AUTH)) {
            throw new RuntimeException();
        }
        if (!getArgument(args).equals("600.00")) {
            throw new RuntimeException();            
        }
        if (Integer.valueOf(getArgument(args)) != Sample.HYPOTHETICAL_LOCAL_ACCOUNT) {
            throw new RuntimeException();            
        }
    }
}

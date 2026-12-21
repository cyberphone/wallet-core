package request_decode;

import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORDiagnosticNotation;

import org.webpki.wallet_core.AuthorizationRequestDecoder;

public class Sample {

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
        // Created by the Merchant, received by the Wallet.
        var authReq = new AuthorizationRequestDecoder(MERCHANT_REQUEST);
        System.out.println("Amount:\n" + authReq.getPaymentRequest().getAmount() +
                            "\nReceiptUrl:\n" + authReq.getOptionalReceiptUrl());
    }
}

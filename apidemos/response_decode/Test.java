package response_decode;

import org.webpki.wallet_core.AuthorizationRequestEncoder;
import org.webpki.wallet_core.PaymentRequest;

public class Test {
    public static void main(String[] args) {
        var authReq = new AuthorizationRequestEncoder(
            new PaymentRequest("Space Shop",
                               "600.00",
                               "EUR",
                               "20261203.00079",
                               null),
            new String[]{"https://cardnetwork.com", "https://banknet2.org"},
            "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ");
        System.out.println("Result:\n" + 
                            authReq.encode().toString() +
                            "\n" +  authReq.toBase64Url());
    }
}

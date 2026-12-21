package request_encode;

import org.webpki.wallet_core.AuthorizationRequestEncoder;
import org.webpki.wallet_core.PaymentRequest;
import org.webpki.wallet_core.WalletConstants;

public class Sample {
    public static void main(String[] args) {
        var authReq = new AuthorizationRequestEncoder(
            new PaymentRequest("Space Shop",
                               "600.00",
                               "EUR",
                               "20261203.00079",
                               null),
            new String[]{"https://cardnetwork.com", "https://banknet2.org"},
            new String[]{WalletConstants.AUTHZ_RESPONSE_ID},
            "https://spaceshop.com/receipts/20261203.00079.MNloPyPahXxr43flXzufdQ");
        System.out.println("Result:\n" + 
                            authReq.encode().toString());
    }
}

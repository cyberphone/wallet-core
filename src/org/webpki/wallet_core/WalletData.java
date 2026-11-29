package org.webpki.wallet_core;

import org.webpki.cbor.CBORObject;

public class WalletData extends TwoArray{

    String walletName;
    public String getWalletName() {
        return walletName;
    }

    String walletVersion;
    public String getWalletVersion() {
        return walletVersion;
    }

    WalletData(CBORObject cborObject) {
        super(cborObject);
        walletName = getString(0);
        walletVersion = getString(1);
    }

    public WalletData(String walletName, String walletVersion) {
        super(putTwoStrings(walletName, walletVersion));
    }
}

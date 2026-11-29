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

    public WalletData(String walletName, String walletVersion) {
        this(putTwoStrings(walletName, walletVersion));
    }

    WalletData(CBORObject cborObject) {
        super(cborObject);
        walletName = getString(0);
        walletVersion = getString(1);
    }

}

package org.webpki.wallet_core;

import org.webpki.cbor.CBORObject;

/**
 * The <code>WalletData</code> object contains information about the wallet software 
 * which may be of interest to the verifier (bank).
 */
public class WalletData extends TwoArray{

    String walletName;
    /**
     * Get wallet name.
     * @return Name string
     */
    public String getWalletName() {
        return walletName;
    }

    String walletVersion;
    /**
     * Get wallet version.
     * @return Version string
     */
    public String getWalletVersion() {
        return walletVersion;
    }

    /**
     * Construct <code>WalletData</code> object.
     * <p>
     * Currently the only syntax requirement is that
     * strings are "trimmed" and contain at least one character.
     * </p>
     * @param walletName Like <code>"Saturn"</code>.
     * @param walletVersion Like <code>"1.0"</code>.
     */
    public WalletData(String walletName, String walletVersion) {
        this(putTwoStrings(walletName, walletVersion));
    }

    /**
     * Construct <code>WalletData</code> object from CBOR.
     * <p>
     * Identical syntax requirements as {@link #WalletData(String,String)}.
     * </p>
     */
     public WalletData(CBORObject cborObject) {
        super(cborObject);
        walletName = getString(0);
        walletVersion = getString(1);
    }

}

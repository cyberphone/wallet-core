package org.webpki.wallet_core;

import org.webpki.cbor.CBORObject;

public class PlatformData extends TwoArray{

    String platformName;
    public String getPlatformName() {
        return platformName;
    }

    String platformVersion;
    public String getPlatformVersion() {
        return platformVersion;
    }

    PlatformData(CBORObject cborObject) {
        super(cborObject);
        platformName = getString(0);
        platformVersion = getString(1);
    }

    public PlatformData(String platformName, String platformVersion) {
        super(putTwoStrings(platformName, platformVersion));
    }
}

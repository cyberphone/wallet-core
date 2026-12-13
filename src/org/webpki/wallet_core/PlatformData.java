package org.webpki.wallet_core;

import org.webpki.cbor.CBORObject;

/**
 * The <code>PlatformData</code> array holds platform name and version.
 */
public class PlatformData extends TwoArray{

    String platformName;
    /**
     * Get platform name.
     * @return Platform name.
     */
    public String getPlatformName() {
        return platformName;
    }

    String platformVersion;
    /**
     * Get platform version.
     * @return Platform version.
     */
    public String getPlatformVersion() {
        return platformVersion;
    }

    /**
     * Constructor.
     * @param platformName See: ${SignedAuthorization.PLATFORM_DATA_NAME}
     * @param platformVersion See: ${SignedAuthorization.PLATFORM_DATA_NAME}
     */
    public PlatformData(String platformName, String platformVersion) {
        this(putTwoStrings(platformName, platformVersion));
    }

    PlatformData(CBORObject cborObject) {
        super(cborObject);
        platformName = getString(0);
        platformVersion = getString(1);
    }
}

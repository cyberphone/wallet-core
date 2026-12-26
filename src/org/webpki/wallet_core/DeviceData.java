package org.webpki.wallet_core;

import org.webpki.cbor.CBORObject;

/**
 * The <code>DeviceData</code> array holds device hardware name and version.
 */
public class DeviceData extends TwoArray{

    String deviceName;
    /**
     * Get device name.
     * @return Device name.
     */
    public String getDeviceName() {
        return deviceName;
    }

    String deviceVersion;
    /**
     * Get device version.
     * @return Device version.
     */
    public String getDeviceVersion() {
        return deviceVersion;
    }

    /**
     * Constructor.
     * @param deviceName See: ${SignedAuthorization.DEVICE_DATA_NAME}
     * @param deviceVersion See: ${SignedAuthorization.DEVICE_DATA_NAME}
     */
    public DeviceData(String deviceName, String deviceVersion) {
        this(putTwoStrings(deviceName, deviceVersion));
    }

    DeviceData(CBORObject cborObject) {
        super(cborObject);
        deviceName = getString(0);
        deviceVersion = getString(1);
    }
}

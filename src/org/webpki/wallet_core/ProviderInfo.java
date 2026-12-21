package org.webpki.wallet_core;

import static org.webpki.wallet_core.MessageCommon.*;

import org.webpki.cbor.CBORMap;
import org.webpki.cbor.CBORObject;
import org.webpki.cbor.CBORString;

/**
 * The <code>ProviderInfo</code> class holds payment network core data.
 */
public class ProviderInfo extends MapCommon {

    static final String PAYMENT_NETWORK_NAME = "paymentNetwork";
    static final String SERVICE_LOCATOR_NAME = "serviceLocator";

    private String networkId;
    /**
     * Get netword Id.
     * @return
     */
    public String getNetworkId() {
        return networkId;
    }

    private String serviceLocator;
    /**
     * Get service locator.
     * @return
     */
    public String getServiceLocator() {
        return serviceLocator;
    }

    ProviderInfo() {
        super(null);  // Only used for the document generator.
    }

    /**
     * Constructor.
     * @param networkId See: ${UnencryptedData.PROVIDER_INFO_NAME}.
     * @param serviceLocator See: ${UnencryptedData.PROVIDER_INFO_NAME}.
     */
    public ProviderInfo(String networkId, String serviceLocator) {
        this(new CBORMap()
                .set(PAYMENT_NETWORK_LBL, new CBORString(networkId))
                .set(SERVICE_LOCATOR_LBL, new CBORString(serviceLocator)));
    }

    /**
     * Constructor.
     * @param providerInfo
     */
    public ProviderInfo(CBORObject providerInfo) {
        super(providerInfo);
        networkId = getMapString(PAYMENT_NETWORK_LBL, ANY_STRING_PATTERN);
        serviceLocator = getMapString(SERVICE_LOCATOR_LBL, ANY_STRING_PATTERN);
    }

    @Override
    String getTableString() {
        return new Table()

            .add(PAYMENT_NETWORK_LBL, PAYMENT_NETWORK_NAME, Types.TSTR,
                CreateDocument.copyCredentialDatabaseAttribute(PAYMENT_NETWORK_NAME))

            .add(SERVICE_LOCATOR_LBL, SERVICE_LOCATOR_NAME, Types.TSTR,
                CreateDocument.copyCredentialDatabaseAttribute(SERVICE_LOCATOR_NAME))

            .getTableString();
    }

    @Override
    String getTitle() {
        return "Provider Info";
    }
}

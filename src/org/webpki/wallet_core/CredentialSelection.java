package org.webpki.wallet_core;

/**
 * The <code>Signature</code> class holds an <code>CSF</code> container.
 * Note that this class is only used for documentation purposes.
 */
class CredentialSelection extends TableExecutor {

    CredentialSelection() {}

    @Override
    String getTableString() {
        return "";
    }

    @Override
    String getBeforeText() {
        return 
            "In order for a credential to be selectable in the ${href.wallet-request-ui}, " +
            "following conditions must be met:<ul style='padding-top:0;margin-top:0'>" +

            "<li>One of the entries in " +
            CreateDocument.putAttribute(AuthorizationRequestDecoder.class,
                                        AuthorizationRequestDecoder.PAYMENT_NETWORKS_NAME) +
            " matches the " + 
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.PAYMENT_NETWORK_NAME) + ".</li>" +

            "<li>One of the entries in " +
            CreateDocument.putAttribute(AuthorizationRequestDecoder.class,
                                        AuthorizationRequestDecoder.AUTHZ_METHODS_NAME) +
            " matches the " + 
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.AUTHZ_METHOD_NAME) + ".</li>" +

            "<li>Current date/time is &ge; than " +
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.ISSUED_NAME) + 
            ", and &lt; than " +
            CreateDocument.putAttribute(CredentialDatabase.class,
                                        CredentialDatabase.EXPIRES_NAME) + 
            ".</li>" +

            "</ul>";
    }

    @Override
    String getTitle() {
        return "Credential Selection";
    }
}

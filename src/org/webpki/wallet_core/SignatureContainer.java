package org.webpki.wallet_core;

import org.webpki.cbor.CBORCryptoConstants;

/**
 * The <code>Signature</code> class holds an <code>CSF</code> container.
 * Note that this class is only used for documentation purposes.
 */
class SignatureContainer extends TableExecutor {

    static final String ALGORITHM_NAME       = "algorithm";
    static final String KEY_ID_NAME          = KeyEncryption.KEY_ID_NAME;
    static final String PUBLIC_KEY_NAME      = KeyEncryption.PUBLIC_KEY_NAME;
    static final String SIGNATURE_VALUE_NAME = "signatureValue";

    SignatureContainer() {}

    @Override
    String getTableString() {
        return new Table()

            .add(CBORCryptoConstants.CXF_ALGORITHM_LBL, ALGORITHM_NAME, Types.INT32, 
                "Copy of the " + 
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.AUTHZ_ALG_NAME) +
                " attribute of the selected payment credential in the " +
                "${href.credential-database}.")

            .add(CBORCryptoConstants.CXF_KEY_ID_LBL, KEY_ID_NAME, Types.ANY,
                "<i>Optional</i>: Copy of the " + 
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.AUTHZ_KEY_ID_NAME) +
                " attribute of the selected payment credential in the " +
                "${href.credential-database}.")

            .add(CBORCryptoConstants.CXF_PUBLIC_KEY_LBL, PUBLIC_KEY_NAME, Types.MAP,
                "<i>Optional</i>: Copy of the " + 
                CreateDocument.putAttribute(CredentialDatabase.class,
                                            CredentialDatabase.AUTHZ_PUBLIC_KEY_NAME) +
                " object of the selected payment credential in the " +
                "${href.credential-database}." +
                "<div style='padding-top:0.5em'>" +
                "Note that <kbd>" + KEY_ID_NAME + "</kbd> and <kbd>" + PUBLIC_KEY_NAME +
                "</kbd> are <i>mutually exclusive</i>.</div>")

            .add(CBORCryptoConstants.CSF_SIGNATURE_VALUE_LBL, SIGNATURE_VALUE_NAME, Types.BSTR,
                "Signature value.")

            .getTableString();
    }

    @Override
    String getBeforeText() {
        return "The ${href.csf} container <code>map</code> labels used by this specification " +
               "are as follows:</div>";
    }

    @Override
    String getTitle() {
        return "Signature Container";
    }
}

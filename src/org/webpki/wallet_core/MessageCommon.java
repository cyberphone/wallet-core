package org.webpki.wallet_core;

import java.util.ArrayList;

import java.util.regex.Pattern;

import org.webpki.cbor.CBORArray;
import org.webpki.cbor.CBORInt;
import org.webpki.cbor.CBORObject;

class MessageCommon {

    // Authorization Request
    static final CBORInt PAYMENT_REQUEST_LBL     = new CBORInt(1); 
    static final CBORInt PAYMENT_NETWORKS_LBL    = new CBORInt(2);
    static final CBORInt AUTHZ_METHODS_LBL       = new CBORInt(3);
    static final CBORInt RECEIPT_URL_LBL         = new CBORInt(4);

    // Payment Request
    static final CBORInt COMMON_NAME_LBL         = new CBORInt(1); 
    static final CBORInt AMOUNT_LBL              = new CBORInt(2); 
    static final CBORInt CURRENCY_LBL            = new CBORInt(3);
    static final CBORInt REFERENCE_ID_LBL        = new CBORInt(4);
    static final CBORInt NON_DIRECT_PAYMENT_LBL  = new CBORInt(5); 
 
    // Unencryptef Data
    // PAYMENT_REQUEST_LBL
    static final CBORInt PROVIDER_INFO_LBL       = new CBORInt(2);
    static final CBORInt LANGUAGE_LBL            = new CBORInt(3);
    static final CBORInt PAYEE_HOST_LBL          = new CBORInt(4);

    static final CBORInt PAYMENT_NETWORK_LBL          = new CBORInt(1); 
    static final CBORInt SERVICE_LOCATOR_LBL     = new CBORInt(2);

    // Signed Authorization
    static final CBORInt UNENCRYPTED_DATA_LBL    = new CBORInt(1);
    static final CBORInt RESPONSE_ENCRYPTION_LBL = new CBORInt(2);
    static final CBORInt ACCOUNT_ID_LBL          = new CBORInt(3);
    static final CBORInt SERIAL_NUMBER_LBL       = new CBORInt(4);
    static final CBORInt TIME_STAMP_LBL          = new CBORInt(5);
    static final CBORInt PLATFORM_DATA_LBL       = new CBORInt(6);   
    static final CBORInt WALLET_DATA_LBL         = new CBORInt(7);
    static final CBORInt LOCATION_LBL            = new CBORInt(8);

    // Response Encryption
    static final CBORInt ALGORITHM_LBL           = new CBORInt(1);
    static final CBORInt INSTANCE_KEY_LBL        = new CBORInt(2);

    static final Pattern URL_PATH_PATTERN        = Pattern.compile("^https:\\/\\/\\S+\\/\\S+$");
    static final Pattern ANY_STRING_PATTERN      = Pattern.compile("^\\S+$");
    static final Pattern LANGUAGE_PATTERN        = Pattern.compile("^[a-z]{2,3}$");
    static final Pattern COMMON_NAME_PATTERN     = Pattern.compile("^\\S+(\\s?\\S)*$");
    static final Pattern AMOUNT_PATTERN          = Pattern.compile("^(0|[1-9]\\d{0,17})\\.\\d{2}$");
    static final Pattern CURRENCY_PATTERN        = Pattern.compile("^[A-Z]{3}$");
    static final Pattern REFERENCE_ID_PATTERN    = Pattern.compile("^\\S{6,}$");

    static final int MAX_SUPPORTED_NETWORKS      = 20;

    enum SIGNED_AUTHZ {
        unencryptedData (UNENCRYPTED_DATA_LBL);

        CBORInt label;

        SIGNED_AUTHZ(CBORInt label) {
            this.label = label;
        }
    }

    static final int  MAX_ERROR_MESSAGE       = 100;

    static void walletError(String format, Object... args) {
        String error = String.format(format, args);
        if (error.length() > MAX_ERROR_MESSAGE) {
            error = error.substring(0, MAX_ERROR_MESSAGE - 3) + " ...";
        }
        throw new WalletException(error);
    }

    static String checkString(String string, Pattern pattern) {
        if (!pattern.matcher(string).matches()) {
            MessageCommon.walletError(ERROR_STRING_BAD_PATTERN, string, pattern.toString());
        }
        return string;
    }

    static String getAnyString(CBORObject cborObject) {
        return checkString(cborObject.getString(), ANY_STRING_PATTERN);
    }

    static ArrayList<CBORObject> getArray(CBORObject cborObject, int expectedElements) {
        CBORArray array = cborObject.getArray();
        if (array.size() == 0 || expectedElements < 0 ?
                     array.size() > -expectedElements : array.size() != expectedElements) {
            walletError(ERROR_ARRAY_SIZE_OUT_OF_RANGE, array.size());
        }
        return array.toArray();
    }

    static String[] checkForDuplicates(String stringArray[]) {
        for (int i = 0; i < stringArray.length; i++) {
            for (int q = i + 1; q < stringArray.length; q++) {
                if (stringArray[i].equals(stringArray[q])) {
                    walletError("Duplicate: \"%s\"", stringArray[i]);
                }
            }
        }
        return stringArray;
    }

    static final String ERROR_UNKNOWN_REQUEST_TYPE = 
        "Unknown request type \"%s\"";

    static final String ERROR_UNKNOWN_AUTHZ_METHOD = 
        "Unknown authorization method \"%s\"";

    static final String ERROR_ARRAY_SIZE_OUT_OF_RANGE = 
        "Array size out of range: %d";

    static final String ERROR_STRING_BAD_PATTERN = 
        "String \"%s\" does not match pattern \"%s\"";

    static final String ERROR_MISSING_CALL =
        "Missing call to \"%s()\"";

    static final String ERROR_MULTIPLE_CALLS = 
        "Multiple calls to \"%s()\"";

    static final String RSA_ALGORITHMS_NOT_SUPPORTED = 
        "RSA algorithms are not supported";

    static final String ERROR_MUST_NOT_BE_NULL =
        "\"%s\" must not be null";
}

package org.webpki.wallet_core;

enum Types {

    ARRAY ("[]"), 
    MAP   ("{}"), 
    TSTR  ("tstr"), 
    BSTR  ("bstr"), 
    ANY   ("any"), 
    COTX  ("cotx"),
    INT32 ("int32");

    String html;

    Types(String html) {
        this.html = html;
    }

    String getHTML() {
        return html;
    }
}

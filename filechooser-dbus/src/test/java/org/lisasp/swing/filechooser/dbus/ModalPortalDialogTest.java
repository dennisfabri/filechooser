package org.lisasp.swing.filechooser.dbus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModalPortalDialogTest {

    @Test
    void requestPathIsDerivedFromSenderAndToken() {
        assertEquals("/org/freedesktop/portal/desktop/request/1_42/filechooser7",
                     ModalPortalDialog.requestPath(":1.42", "filechooser7"));
    }
}

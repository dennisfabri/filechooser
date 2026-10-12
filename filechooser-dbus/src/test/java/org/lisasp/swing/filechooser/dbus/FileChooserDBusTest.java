package org.lisasp.swing.filechooser.dbus;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Window;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.freedesktop.dbus.exceptions.DBusException;
import org.freedesktop.dbus.types.Variant;
import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.FileChooserFailedException;

class FileChooserDBusTest {

    private int connects;

    private FileChooserDBus chooserWith(PortalDialog dialog) {
        return new FileChooserDBus(() -> {
            connects++;
            return new FileChooserDBus.Portal(null, dialog);
        });
    }

    @Test
    void selectedFilesAreReturned() {
        FileChooserDBus chooser = chooserWith(answering(Optional.of(Map.of("uris", new Variant<>(List.of("file:///tmp/a.wk"), "as")))));

        assertArrayEquals(new String[] { "/tmp/a.wk" }, chooser.openFiles("", null, null, null));
    }

    @Test
    void cancelledDialogReturnsNull() {
        FileChooserDBus chooser = chooserWith(answering(Optional.empty()));

        assertNull(chooser.openFile("", null, null, null));
    }

    @Test
    void failedRequestThrows() {
        FileChooserDBus chooser = chooserWith((parent, request) -> {
            throw new DBusException("portal crashed");
        });

        assertThrows(FileChooserFailedException.class, () -> chooser.saveFile("", null, null, null));
    }

    @Test
    void unavailablePortalThrows() {
        FileChooserDBus chooser = new FileChooserDBus(() -> {
            throw new DBusException("no session bus");
        });

        assertThrows(FileChooserFailedException.class, () -> chooser.chooseDirectory(null, null));
    }

    @Test
    void portalIsConnectedOnce() {
        FileChooserDBus chooser = chooserWith(answering(Optional.empty()));

        chooser.openFile("", null, null, null);
        chooser.openFile("", null, null, null);

        assertEquals(1, connects);
    }

    private static PortalDialog answering(Optional<Map<String, Variant<?>>> results) {
        return (Window parent, PortalDialog.Request request) -> results;
    }
}

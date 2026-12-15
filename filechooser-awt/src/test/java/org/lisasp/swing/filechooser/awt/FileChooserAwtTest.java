package org.lisasp.swing.filechooser.awt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.ChooserType;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

class FileChooserAwtTest {

    private static final SimpleFileFilter[] FILTERS = { new SimpleFileFilter("Wettkampf", "wk"),
                                                        new SimpleFileFilter("Tabelle", "xls", "xlsx") };

    @Test
    void fileMatchingAnyFilterIsShown() {
        assertTrue(FileChooserAwt.matchesAny("Ergebnisse.xlsx", FILTERS));
    }

    @Test
    void suffixIsComparedIgnoringCase() {
        assertTrue(FileChooserAwt.matchesAny("DM2026.WK", FILTERS));
    }

    @Test
    void fileMatchingNoFilterIsHidden() {
        assertFalse(FileChooserAwt.matchesAny("notizen.txt", FILTERS));
    }

    @Test
    void suffixMustBeAtTheEnd() {
        assertFalse(FileChooserAwt.matchesAny("dm.wk.bak", FILTERS));
    }

    @Test
    void directoriesAreSupportedOnMac() {
        assertTrue(FileChooserAwt.supportsDirectories("Mac OS X"));
    }

    @Test
    void directoriesAreNotSupportedElsewhere() {
        assertFalse(FileChooserAwt.supportsDirectories("Linux"));
        assertFalse(FileChooserAwt.supportsDirectories("Windows 11"));
        assertFalse(FileChooserAwt.supportsDirectories("FreeBSD"));
    }

    @Test
    void filesAreAlwaysSupported() {
        assertTrue(new FileChooserAwt().isSupported(ChooserType.FILE));
    }

    @Test
    void directoryModeIsSetWhileTheDialogIsShown() {
        String during = FileChooserAwt.inMacDirectoryMode(
                () -> System.getProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY));

        assertEquals("true", during);
    }

    @Test
    void directoryModeIsClearedAfterwards() {
        System.clearProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY);

        FileChooserAwt.inMacDirectoryMode(() -> "/tmp");

        assertNull(System.getProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY));
    }

    @Test
    void previousValueIsRestoredAfterAFailure() {
        System.setProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY, "false");
        try {
            assertThrows(IllegalStateException.class, () -> FileChooserAwt.inMacDirectoryMode(() -> {
                throw new IllegalStateException("dialog failed");
            }));

            assertEquals("false", System.getProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY));
        } finally {
            System.clearProperty(FileChooserAwt.MAC_DIRECTORY_PROPERTY);
        }
    }
}

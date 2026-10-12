package org.lisasp.swing.filechooser.awt;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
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
}

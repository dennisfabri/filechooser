package org.lisasp.swing.filechooser.platform;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.SafeFileChooser;
import org.lisasp.swing.filechooser.l2f.FileChooserL2f;

class PlatformFileChooserTest {

    @Test
    void linuxUsesThePortalWithFallbacks() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.create("Linux"));
    }

    @Test
    void otherSystemsUseTheSwingChooser() {
        assertInstanceOf(FileChooserL2f.class, PlatformFileChooser.create("Mac OS X"));
    }
}

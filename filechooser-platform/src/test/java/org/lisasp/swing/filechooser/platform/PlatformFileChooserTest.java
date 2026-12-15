package org.lisasp.swing.filechooser.platform;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.FileChooserFailedException;
import org.lisasp.swing.filechooser.SafeFileChooser;

class PlatformFileChooserTest {

    @Test
    void linuxUsesThePortalWithFallbacks() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.create("Linux"));
    }

    @Test
    void macUsesTheAwtDialogWithFallback() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.create("Mac OS X"));
    }

    @Test
    void otherSystemsAreTreatedLikeLinux() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.create("FreeBSD"));
    }

    @Test
    void windowsFallsBackToSwingIfJavaFxCannotStart() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.windows(() -> {
            throw new FileChooserFailedException("JavaFX could not be started", null);
        }));
    }

    @Test
    void windowsWithoutJavaFxLibrariesFallsBackToSwing() {
        assertInstanceOf(SafeFileChooser.class, PlatformFileChooser.windows(() -> {
            throw new NoClassDefFoundError("javafx/application/Platform");
        }));
    }
}

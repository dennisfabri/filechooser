package org.lisasp.swing.filechooser.platform;

import java.lang.System.Logger.Level;
import java.util.Locale;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;

import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.FileChooserUtils;
import org.lisasp.swing.filechooser.SafeFileChooser;
import org.lisasp.swing.filechooser.awt.FileChooserAwt;
import org.lisasp.swing.filechooser.dbus.FileChooserDBus;
import org.lisasp.swing.filechooser.jfx.FileChooserJFX;
import org.lisasp.swing.filechooser.l2f.FileChooserL2f;

/**
 * The native file dialog of each platform: JavaFX on Windows, the XDG Desktop Portal on Linux (falling back to the AWT
 * dialog), the Swing dialog elsewhere.
 */
public final class PlatformFileChooser {

    private static final System.Logger log = System.getLogger(PlatformFileChooser.class.getName());

    private PlatformFileChooser() {
    }

    /**
     * Installs the file chooser of this platform in {@link FileChooserUtils}.
     */
    public static void initialize() {
        FileChooserUtils.initialize(create());
        SwingUtilities.invokeLater(PlatformFileChooser::preloadSwingChooser);
    }

    public static FileChooser create() {
        return create(System.getProperty("os.name", ""));
    }

    /** Loading {@link FileChooserJFX} starts the JavaFX platform, so it is only touched on Windows. */
    static FileChooser create(String osName) {
        String os = osName.toLowerCase(Locale.ROOT);
        if (os.startsWith("windows")) {
            return new FileChooserJFX();
        }
        if (os.startsWith("linux")) {
            return new SafeFileChooser(new FileChooserDBus(), new FileChooserAwt(new FileChooserL2f()));
        }
        return new FileChooserL2f();
    }

    /** The first JFileChooser of a session takes long to create; the Swing fallbacks then open without delay. */
    private static void preloadSwingChooser() {
        try {
            new JFileChooser();
        } catch (RuntimeException e) {
            log.log(Level.WARNING, "Preloading the Swing file chooser failed", e);
        }
    }
}

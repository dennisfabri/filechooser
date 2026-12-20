package org.lisasp.swing.filechooser.platform;

import java.lang.System.Logger.Level;
import java.util.Locale;
import java.util.function.Supplier;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;

import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.FileChooserFailedException;
import org.lisasp.swing.filechooser.FileChooserUtils;
import org.lisasp.swing.filechooser.SafeFileChooser;
import org.lisasp.swing.filechooser.awt.FileChooserAwt;
import org.lisasp.swing.filechooser.dbus.FileChooserDBus;
import org.lisasp.swing.filechooser.jfx.FileChooserJFX;
import org.lisasp.swing.filechooser.swing.FileChooserSwing;

/**
 * The native file dialogs of each platform, each with fallbacks ({@link SafeFileChooser}):
 * <ul>
 * <li>Windows: JavaFX, then Swing.</li>
 * <li>macOS: the AWT dialog (the system panel), then Swing.</li>
 * <li>Everything else (Linux, BSD, ...): the XDG Desktop Portal, then the AWT dialog (GTK, files only), then
 * Swing.</li>
 * </ul>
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
            return windows(FileChooserJFX::new);
        }
        FileChooser awt = new FileChooserAwt();
        FileChooser swing = new FileChooserSwing();
        if (os.startsWith("mac")) {
            return SafeFileChooser.builder().files(awt, swing).directories(awt, swing).build();
        }
        FileChooser portal = new FileChooserDBus();
        return SafeFileChooser.builder().files(portal, awt, swing).directories(portal, awt, swing).build();
    }

    /** JavaFX is started here, at application start; if that fails, only the Swing dialog is used. */
    static FileChooser windows(Supplier<FileChooser> javaFx) {
        FileChooser swing = new FileChooserSwing();
        try {
            FileChooser jfx = javaFx.get();
            return SafeFileChooser.builder().files(jfx, swing).directories(jfx, swing).build();
        } catch (FileChooserFailedException | LinkageError e) {
            log.log(Level.WARNING, "JavaFX file chooser is not available, using the Swing file chooser", e);
            return SafeFileChooser.builder().files(swing).directories(swing).build();
        }
    }

    /** The first JFileChooser of a session takes long to create; the Swing fallbacks then open without delay. */
    private static void preloadSwingChooser() {
        log.log(Level.DEBUG, "Preloading the Swing file chooser");
        try {
            new JFileChooser();
            log.log(Level.DEBUG, "Swing file chooser preloaded");
        } catch (RuntimeException e) {
            log.log(Level.WARNING, "Preloading the Swing file chooser failed", e);
        }
    }
}

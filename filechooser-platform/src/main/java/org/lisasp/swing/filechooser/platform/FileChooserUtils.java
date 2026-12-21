package org.lisasp.swing.filechooser.platform;

import java.awt.Window;

import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * The file dialogs of this platform ({@link PlatformFileChooser}). They open in the directory used last.
 */
public final class FileChooserUtils {

    private static final FileDialogs DIALOGS = new FileDialogs(PlatformFileChooser::initialize);

    private FileChooserUtils() {
    }

    /**
     * Creates the file chooser of this platform, which may take a while: on Windows it starts JavaFX. Without this call
     * the first dialog does it. Further calls have no effect.
     */
    public static void initialize() {
        DIALOGS.initialize();
    }

    /**
     * @return whether the directory exists and is used from now on
     */
    public static boolean setBaseDir(String directory) {
        return DIALOGS.setBaseDir(directory);
    }

    public static boolean setBaseDirFromFile(String filename) {
        return DIALOGS.setBaseDirFromFile(filename);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String openFile(Window parent, SimpleFileFilter... ff) {
        return DIALOGS.openFile(parent, null, ff);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String openFile(Window parent, String title, SimpleFileFilter... ff) {
        return DIALOGS.openFile(parent, title, ff);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String saveFile(Window parent, SimpleFileFilter... ff) {
        return DIALOGS.saveFile(parent, null, ff);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String saveFile(Window parent, String title, SimpleFileFilter... ff) {
        return DIALOGS.saveFile(parent, title, ff);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String[] openFiles(Window parent, SimpleFileFilter... ff) {
        return DIALOGS.openFiles(parent, null, ff);
    }

    /**
     * @return {@code null} if no file was chosen
     */
    public static String[] openFiles(Window parent, String title, SimpleFileFilter... ff) {
        return DIALOGS.openFiles(parent, title, ff);
    }

    /**
     * @return {@code null} if no directory was chosen
     */
    public static String chooseDirectory(Window parent) {
        return DIALOGS.chooseDirectory(parent);
    }
}

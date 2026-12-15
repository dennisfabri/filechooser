package org.lisasp.swing.filechooser.awt;

import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Supplier;

import org.lisasp.swing.filechooser.ChooserType;
import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.FileChooserFailedException;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Uses {@link FileDialog}, which shows the native dialog of the platform (GTK on Linux, the system panel on macOS).
 * <p>
 * {@link FileDialog} offers no selectable filters: all filters are combined into one. Filename filters are ignored
 * on Windows. Directories can only be chosen on macOS ({@link #isSupported(ChooserType)}).
 */
public class FileChooserAwt implements FileChooser {

    /** Makes {@link FileDialog} on macOS choose directories instead of files while it is set. */
    static final String MAC_DIRECTORY_PROPERTY = "apple.awt.fileDialogForDirectories";

    private final boolean directoriesSupported = supportsDirectories(System.getProperty("os.name", ""));

    static boolean supportsDirectories(String osName) {
        return osName.toLowerCase(Locale.ROOT).startsWith("mac");
    }

    @Override
    public boolean isSupported(ChooserType type) {
        return type == ChooserType.FILE || directoriesSupported;
    }

    @Override
    public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        FileDialog dialog = createDialog(title, FileDialog.LOAD, ff, directory, parent);
        dialog.setMultipleMode(true);
        dialog.setVisible(true);
        return Arrays.stream(dialog.getFiles()).map(File::getAbsolutePath).toArray(String[]::new);
    }

    @Override
    public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return show(createDialog(title, FileDialog.LOAD, ff, directory, parent));
    }

    @Override
    public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return show(createDialog(title, FileDialog.SAVE, ff, directory, parent));
    }

    @Override
    public String chooseDirectory(String directory, Window parent) {
        if (!directoriesSupported) {
            throw new FileChooserFailedException("FileDialog can choose directories on macOS only", null);
        }
        FileDialog dialog = createDialog(null, FileDialog.LOAD, null, directory, parent);
        return inMacDirectoryMode(() -> show(dialog));
    }

    /** Runs the action with {@link #MAC_DIRECTORY_PROPERTY} set and restores the previous value afterwards. */
    static synchronized <T> T inMacDirectoryMode(Supplier<T> action) {
        String previous = System.getProperty(MAC_DIRECTORY_PROPERTY);
        System.setProperty(MAC_DIRECTORY_PROPERTY, "true");
        try {
            return action.get();
        } finally {
            if (previous == null) {
                System.clearProperty(MAC_DIRECTORY_PROPERTY);
            } else {
                System.setProperty(MAC_DIRECTORY_PROPERTY, previous);
            }
        }
    }

    private static String show(FileDialog dialog) {
        dialog.setVisible(true);
        if (dialog.getFile() == null) {
            return null;
        }
        return new File(dialog.getDirectory(), dialog.getFile()).getAbsolutePath();
    }

    private static FileDialog createDialog(String title, int mode, SimpleFileFilter[] ff, String directory,
                                           Window parent) {
        String nonNullTitle = title == null ? "" : title;
        FileDialog dialog = switch (parent) {
            case Frame frame -> new FileDialog(frame, nonNullTitle, mode);
            case Dialog owner -> new FileDialog(owner, nonNullTitle, mode);
            case null, default -> new FileDialog((Frame) null, nonNullTitle, mode);
        };
        if (directory != null && !directory.isBlank()) {
            dialog.setDirectory(directory);
        }
        if (ff != null && ff.length > 0) {
            dialog.setFilenameFilter((dir, name) -> matchesAny(name, ff));
        }
        return dialog;
    }

    static boolean matchesAny(String filename, SimpleFileFilter[] filters) {
        String name = filename.toLowerCase();
        return Arrays.stream(filters)
                     .filter(f -> f != null)
                     .flatMap(f -> Arrays.stream(f.getSuffixes()))
                     .anyMatch(suffix -> name.endsWith(suffix.toLowerCase()));
    }
}

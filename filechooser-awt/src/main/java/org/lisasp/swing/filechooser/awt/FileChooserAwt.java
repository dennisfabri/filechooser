package org.lisasp.swing.filechooser.awt;

import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import java.util.Arrays;

import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Uses {@link FileDialog}, which shows the native dialog of the platform (GTK on Linux).
 * <p>
 * {@link FileDialog} offers no selectable filters: all filters are combined into one. Filename filters are ignored
 * on Windows. Directories cannot be chosen, so {@link #chooseDirectory(String, Window)} is delegated.
 */
public class FileChooserAwt implements FileChooser {

    private final FileChooser directoryChooser;

    /**
     * @param directoryChooser used for {@link #chooseDirectory(String, Window)}
     */
    public FileChooserAwt(FileChooser directoryChooser) {
        this.directoryChooser = directoryChooser;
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
        return directoryChooser.chooseDirectory(directory, parent);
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

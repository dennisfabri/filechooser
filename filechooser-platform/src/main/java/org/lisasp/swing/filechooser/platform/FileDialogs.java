package org.lisasp.swing.filechooser.platform;

import java.awt.Window;
import java.io.File;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;

import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Opens the dialogs of a {@link FileChooser} in the directory used last. No lock is held while a dialog is open: a
 * dialog shown by one thread would otherwise block the event dispatch thread, which the dialog itself may need.
 */
final class FileDialogs {

    private final Supplier<FileChooser> factory;

    private FileChooser fileChooser;
    private volatile String directory;

    /**
     * @param factory called once, by {@link #initialize()} or by the first dialog
     */
    FileDialogs(Supplier<FileChooser> factory) {
        this.factory = factory;
    }

    void initialize() {
        fileChooser();
    }

    private synchronized FileChooser fileChooser() {
        if (fileChooser == null) {
            fileChooser = factory.get();
        }
        return fileChooser;
    }

    boolean setBaseDir(String newDirectory) {
        if (!directoryExists(newDirectory)) {
            return false;
        }
        directory = newDirectory;
        return true;
    }

    boolean setBaseDirFromFile(String filename) {
        return filename != null && setBaseDir(new File(filename).getParent());
    }

    String openFile(Window parent, String title, SimpleFileFilter... ff) {
        return chooseFile(dir -> fileChooser().openFile(title, ff, dir, parent), ff);
    }

    String saveFile(Window parent, String title, SimpleFileFilter... ff) {
        return chooseFile(dir -> fileChooser().saveFile(title, ff, dir, parent), ff);
    }

    String[] openFiles(Window parent, String title, SimpleFileFilter... ff) {
        String[] filenames = fileChooser().openFiles(title, ff, existingDirectory(), parent);
        if (filenames == null || filenames.length == 0) {
            return filenames;
        }
        setBaseDirFromFile(filenames[0]);
        return Arrays.stream(filenames).map(filename -> appendSuffixIfNecessary(filename, ff)).toArray(String[]::new);
    }

    String chooseDirectory(Window parent) {
        String chosen = fileChooser().chooseDirectory(existingDirectory(), parent);
        setBaseDir(chosen);
        return chosen;
    }

    private String chooseFile(Function<String, String> dialog, SimpleFileFilter[] ff) {
        String filename = dialog.apply(existingDirectory());
        setBaseDirFromFile(filename);
        return appendSuffixIfNecessary(filename, ff);
    }

    private String existingDirectory() {
        String current = directory;
        return directoryExists(current) ? current : null;
    }

    private static boolean directoryExists(String directory) {
        return directory != null && new File(directory).isDirectory();
    }

    private static String appendSuffixIfNecessary(String filename, SimpleFileFilter[] filters) {
        if (filename == null || filters == null || filters.length == 0) {
            return filename;
        }
        if (Arrays.stream(filters).noneMatch(filter -> filter.accept(new File(filename)))) {
            return filename + filters[0].getSuffixes()[0];
        }
        return filename;
    }
}

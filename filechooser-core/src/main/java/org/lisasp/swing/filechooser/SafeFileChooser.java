package org.lisasp.swing.filechooser;

import java.awt.Window;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Chooses files and directories with separate chains of file choosers, created by {@link #builder()}.
 * <p>
 * Each chain uses its first file chooser. If the current one fails, the request is repeated with the next one, which
 * is then used for this chain from now on. A {@link FileSelectionException} is no failure of the file chooser and is
 * passed on unchanged. Failures of the last file chooser are passed on as {@link FileChooserFailedException}.
 */
public final class SafeFileChooser implements FileChooser {

    private static final System.Logger log = System.getLogger(SafeFileChooser.class.getName());

    private final Chain files;
    private final Chain directories;

    private SafeFileChooser(Chain files, Chain directories) {
        this.files = files;
        this.directories = directories;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return files.request(fc -> fc.openFiles(title, ff, directory, parent));
    }

    @Override
    public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return files.request(fc -> fc.openFile(title, ff, directory, parent));
    }

    @Override
    public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return files.request(fc -> fc.saveFile(title, ff, directory, parent));
    }

    @Override
    public String chooseDirectory(String directory, Window parent) {
        return directories.request(fc -> fc.chooseDirectory(directory, parent));
    }

    /**
     * Collects the file choosers of both chains in order of preference. File choosers that do not support the type of
     * a chain ({@link FileChooser#isSupported(ChooserType)}) are left out of it.
     */
    public static final class Builder {

        private final List<FileChooser> files = new ArrayList<>();
        private final List<FileChooser> directories = new ArrayList<>();

        private Builder() {
        }

        /**
         * @param fileChoosers appended to the chain for opening and saving files
         */
        public Builder files(FileChooser... fileChoosers) {
            add(files, ChooserType.FILE, fileChoosers);
            return this;
        }

        /**
         * @param fileChoosers appended to the chain for choosing directories
         */
        public Builder directories(FileChooser... fileChoosers) {
            add(directories, ChooserType.DIRECTORY, fileChoosers);
            return this;
        }

        /**
         * @throws IllegalStateException if a chain has no file chooser
         */
        public SafeFileChooser build() {
            return new SafeFileChooser(new Chain(ChooserType.FILE, files), new Chain(ChooserType.DIRECTORY, directories));
        }

        private static void add(List<FileChooser> chain, ChooserType type, FileChooser[] fileChoosers) {
            for (FileChooser fileChooser : fileChoosers) {
                Objects.requireNonNull(fileChooser, "fileChooser");
                if (fileChooser.isSupported(type)) {
                    chain.add(fileChooser);
                }
            }
        }
    }

    private static final class Chain {

        private final List<FileChooser> fileChoosers;
        private final AtomicInteger current = new AtomicInteger();

        Chain(ChooserType type, List<FileChooser> fileChoosers) {
            if (fileChoosers.isEmpty()) {
                throw new IllegalStateException("No file chooser supports " + type + ".");
            }
            this.fileChoosers = List.copyOf(fileChoosers);
        }

        <T> T request(Function<FileChooser, T> request) {
            while (true) {
                int index = current.get();
                FileChooser fileChooser = fileChoosers.get(index);
                try {
                    return request.apply(fileChooser);
                } catch (FileSelectionException e) {
                    throw e;
                } catch (RuntimeException e) {
                    if (index == fileChoosers.size() - 1) {
                        throw asFailure(fileChooser, e);
                    }
                    log.log(Level.WARNING,
                            "File chooser " + name(fileChooser) + " failed, switching to "
                                    + name(fileChoosers.get(index + 1)),
                            e);
                    current.compareAndSet(index, index + 1);
                }
            }
        }

        private static FileChooserFailedException asFailure(FileChooser fileChooser, RuntimeException e) {
            if (e instanceof FileChooserFailedException failed) {
                return failed;
            }
            return new FileChooserFailedException("File chooser " + name(fileChooser) + " failed", e);
        }

        private static String name(FileChooser fileChooser) {
            return fileChooser.getClass().getName();
        }
    }
}

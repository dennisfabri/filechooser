package org.lisasp.swing.filechooser;

import java.awt.Window;
import java.lang.System.Logger.Level;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Uses the first of several file choosers. If the current one fails with a {@link RuntimeException}, the request is
 * repeated with the next one, which is then used from now on. Failures of the last one are passed on.
 */
public class SafeFileChooser implements FileChooser {

    private static final System.Logger log = System.getLogger(SafeFileChooser.class.getName());

    private final List<FileChooser> fileChoosers;
    private final AtomicInteger current = new AtomicInteger();

    /**
     * @param fileChoosers in order of preference
     */
    public SafeFileChooser(FileChooser... fileChoosers) {
        if (fileChoosers.length == 0) {
            throw new IllegalArgumentException("At least one file chooser is required.");
        }
        this.fileChoosers = List.of(fileChoosers);
    }

    @Override
    public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return request(fc -> fc.openFiles(title, ff, directory, parent));
    }

    @Override
    public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return request(fc -> fc.openFile(title, ff, directory, parent));
    }

    @Override
    public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return request(fc -> fc.saveFile(title, ff, directory, parent));
    }

    @Override
    public String chooseDirectory(String directory, Window parent) {
        return request(fc -> fc.chooseDirectory(directory, parent));
    }

    private <T> T request(Function<FileChooser, T> request) {
        while (true) {
            int index = current.get();
            FileChooser fileChooser = fileChoosers.get(index);
            if (index == fileChoosers.size() - 1) {
                return request.apply(fileChooser);
            }
            try {
                return request.apply(fileChooser);
            } catch (RuntimeException e) {
                log.log(Level.WARNING,
                        "File chooser " + fileChooser.getClass().getName() + " failed, switching to "
                                + fileChoosers.get(index + 1).getClass().getName(),
                        e);
                current.compareAndSet(index, index + 1);
            }
        }
    }
}

package org.lisasp.swing.filechooser.platform;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

class FileDialogsTest {

    private static final SimpleFileFilter TEXT = new SimpleFileFilter("Text", "txt");

    @TempDir
    private Path directory;

    private final FakeFileChooser chooser = new FakeFileChooser();
    private int created;
    private final FileDialogs dialogs = new FileDialogs(() -> {
        created++;
        return chooser;
    });

    @Test
    void theFirstDialogInitializesImplicitly() {
        assertEquals(0, created);

        dialogs.openFile(null, null);
        dialogs.openFile(null, null);

        assertEquals(1, created);
    }

    @Test
    void explicitInitializationHappensOnce() {
        dialogs.initialize();
        assertEquals(1, created);

        dialogs.initialize();
        dialogs.openFile(null, null);

        assertEquals(1, created);
    }

    @Test
    void settingTheDirectoryDoesNotInitialize() {
        assertTrue(dialogs.setBaseDir(directory.toString()));

        assertEquals(0, created);
    }

    @Test
    void theDirectoryCanBeSetByAnotherThreadWhileADialogIsOpen() {
        chooser.whileOpen = () -> {
            try {
                assertTrue(CompletableFuture.supplyAsync(() -> dialogs.setBaseDir(directory.toString())).get(5,
                        TimeUnit.SECONDS));
            } catch (TimeoutException e) {
                throw new AssertionError("setBaseDir waits for the open dialog", e);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        };

        dialogs.openFile(null, null);
    }

    @Test
    void theNextDialogOpensInTheDirectoryOfTheChosenFile() {
        chooser.answer = directory.resolve("a.txt").toString();

        dialogs.openFile(null, null, TEXT);
        assertNull(chooser.directory);

        dialogs.saveFile(null, null, TEXT);
        assertEquals(directory.toString(), chooser.directory);
    }

    @Test
    void aDeletedDirectoryIsNotUsed() throws Exception {
        Path deleted = Files.createDirectory(directory.resolve("deleted"));
        dialogs.setBaseDir(deleted.toString());
        Files.delete(deleted);

        dialogs.openFile(null, null);

        assertNull(chooser.directory);
    }

    @Test
    void aMissingSuffixIsAppended() {
        chooser.answer = directory.resolve("a").toString();

        assertEquals(chooser.answer + ".txt", dialogs.saveFile(null, null, TEXT));
        assertArrayEquals(new String[] { chooser.answer + ".txt" }, dialogs.openFiles(null, null, TEXT));
    }

    @Test
    void cancellingReturnsNull() {
        assertNull(dialogs.openFile(null, null, TEXT));
        assertNull(dialogs.openFiles(null, null, TEXT));
        assertNull(dialogs.chooseDirectory(null));
        assertFalse(dialogs.setBaseDirFromFile(null));
    }

    private static final class FakeFileChooser implements FileChooser {

        private String answer;
        private String directory;
        private Runnable whileOpen = () -> {
        };

        @Override
        public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            String filename = show(directory);
            return filename == null ? null : new String[] { filename };
        }

        @Override
        public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            return show(directory);
        }

        @Override
        public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            return show(directory);
        }

        @Override
        public String chooseDirectory(String directory, Window parent) {
            return show(directory);
        }

        private String show(String openedIn) {
            directory = openedIn;
            whileOpen.run();
            return answer;
        }
    }
}

package org.lisasp.swing.filechooser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Window;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

class SafeFileChooserTest {

    private final StubFileChooser first = new StubFileChooser("first");
    private final StubFileChooser second = new StubFileChooser("second");
    private final StubFileChooser last = new StubFileChooser("last");

    private final SafeFileChooser chooser = SafeFileChooser.builder()
                                                           .files(first, second, last)
                                                           .directories(first, second, last)
                                                           .build();

    @Test
    void firstFileChooserIsUsed() {
        assertEquals("first", chooser.openFile("", null, null, null));
        assertEquals(0, second.calls);
    }

    @Test
    void failedRequestIsRepeatedWithNextFileChooser() {
        first.failure = () -> new FileChooserFailedException("first failed", null);

        assertEquals("second", chooser.saveFile("", null, null, null));
    }

    @Test
    void otherRuntimeExceptionsAlsoSwitch() {
        first.failure = () -> new IllegalStateException("first failed");

        assertEquals("second", chooser.openFile("", null, null, null));
    }

    @Test
    void failedFileChooserIsNotUsedAgainForFiles() {
        first.failure = () -> new FileChooserFailedException("first failed", null);
        chooser.openFile("", null, null, null);
        first.failure = null;

        assertEquals("second", chooser.saveFile("", null, null, null));
        assertEquals(1, first.calls);
    }

    @Test
    void fileFailureDoesNotSwitchDirectories() {
        first.failure = () -> new FileChooserFailedException("first failed", null);
        chooser.openFile("", null, null, null);
        first.failure = null;

        assertEquals("first", chooser.chooseDirectory(null, null));
    }

    @Test
    void directoryFailureDoesNotSwitchFiles() {
        first.failure = () -> new FileChooserFailedException("first failed", null);
        assertEquals("second", chooser.chooseDirectory(null, null));
        first.failure = null;

        assertEquals("first", chooser.openFile("", null, null, null));
    }

    @Test
    void severalFailuresSwitchFurther() {
        first.failure = () -> new FileChooserFailedException("first failed", null);
        second.failure = () -> new FileChooserFailedException("second failed", null);

        assertEquals("last", chooser.openFiles("", null, null, null)[0]);
    }

    @Test
    void failureOfLastFileChooserIsPassedOn() {
        FileChooserFailedException failure = new FileChooserFailedException("last failed", null);
        first.failure = () -> new FileChooserFailedException("first failed", null);
        second.failure = () -> new FileChooserFailedException("second failed", null);
        last.failure = () -> failure;

        assertSame(failure, assertThrows(FileChooserFailedException.class, () -> chooser.openFile("", null, null, null)));
    }

    @Test
    void otherFailureOfLastFileChooserIsWrapped() {
        IllegalStateException failure = new IllegalStateException("last failed");
        SafeFileChooser single = SafeFileChooser.builder().files(last).directories(last).build();
        last.failure = () -> failure;

        FileChooserFailedException thrown = assertThrows(FileChooserFailedException.class,
                                                         () -> single.openFile("", null, null, null));
        assertSame(failure, thrown.getCause());
    }

    @Test
    void lastFileChooserIsKeptAfterItFailed() {
        first.failure = () -> new FileChooserFailedException("first failed", null);
        second.failure = () -> new FileChooserFailedException("second failed", null);
        last.failure = () -> new FileChooserFailedException("last failed", null);
        assertThrows(FileChooserFailedException.class, () -> chooser.openFile("", null, null, null));
        last.failure = null;

        assertEquals("last", chooser.openFile("", null, null, null));
        assertEquals(1, first.calls);
        assertEquals(1, second.calls);
    }

    @Test
    void selectionErrorIsPassedOnWithoutSwitching() {
        FileSelectionException failure = new FileSelectionException("not readable", null);
        first.failure = () -> failure;

        assertSame(failure, assertThrows(FileSelectionException.class, () -> chooser.openFile("", null, null, null)));
        first.failure = null;
        assertEquals("first", chooser.openFile("", null, null, null));
        assertEquals(0, second.calls);
    }

    @Test
    void cancelledDialogIsNoFailure() {
        first.cancelling = true;

        assertNull(chooser.openFile("", null, null, null));
        assertNull(chooser.openFile("", null, null, null));
        assertEquals(2, first.calls);
        assertEquals(0, second.calls);
    }

    @Test
    void unsupportedFileChooserIsLeftOut() {
        first.directories = false;

        assertEquals("second", chooser().files(first, second).directories(first, second).build().chooseDirectory(null, null));
        assertEquals(0, first.calls);
    }

    @Test
    void missingFileChainFails() {
        assertThrows(IllegalStateException.class, () -> chooser().directories(first).build());
    }

    @Test
    void missingDirectoryChainFails() {
        assertThrows(IllegalStateException.class, () -> chooser().files(first).build());
    }

    @Test
    void chainWithOnlyUnsupportedFileChoosersFails() {
        first.directories = false;

        assertThrows(IllegalStateException.class, () -> chooser().files(first).directories(first).build());
    }

    @Test
    void nullFileChooserIsRejected() {
        assertThrows(NullPointerException.class, () -> chooser().files((FileChooser) null));
    }

    private static SafeFileChooser.Builder chooser() {
        return SafeFileChooser.builder();
    }

    private static final class StubFileChooser implements FileChooser {
        private final String result;
        private Supplier<RuntimeException> failure;
        private boolean cancelling;
        private boolean directories = true;
        private int calls;

        StubFileChooser(String result) {
            this.result = result;
        }

        private String choose() {
            calls++;
            if (failure != null) {
                throw failure.get();
            }
            return cancelling ? null : result;
        }

        @Override
        public boolean isSupported(ChooserType type) {
            return type == ChooserType.FILE || directories;
        }

        @Override
        public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            String file = choose();
            return file == null ? new String[0] : new String[] { file };
        }

        @Override
        public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            return choose();
        }

        @Override
        public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
            return choose();
        }

        @Override
        public String chooseDirectory(String directory, Window parent) {
            return choose();
        }
    }
}

package org.lisasp.swing.filechooser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Window;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

class SafeFileChooserTest {

    private final StubFileChooser first = new StubFileChooser("first");
    private final StubFileChooser second = new StubFileChooser("second");
    private final StubFileChooser last = new StubFileChooser("last");

    private final SafeFileChooser chooser = new SafeFileChooser(first, second, last);

    @Test
    void firstFileChooserIsUsed() {
        assertEquals("first", chooser.openFile("", null, null, null));
        assertEquals(0, second.calls);
    }

    @Test
    void failedRequestIsRepeatedWithNextFileChooser() {
        first.failing = true;

        assertEquals("second", chooser.saveFile("", null, null, null));
    }

    @Test
    void failedFileChooserIsNotUsedAgain() {
        first.failing = true;
        chooser.openFile("", null, null, null);
        first.failing = false;

        assertEquals("second", chooser.chooseDirectory(null, null));
        assertEquals(1, first.calls);
    }

    @Test
    void severalFailuresSwitchFurther() {
        first.failing = true;
        second.failing = true;

        assertEquals("last", chooser.openFiles("", null, null, null)[0]);
    }

    @Test
    void failureOfLastFileChooserIsPassedOn() {
        first.failing = true;
        second.failing = true;
        last.failing = true;

        assertThrows(FileChooserFailedException.class, () -> chooser.openFile("", null, null, null));
    }

    @Test
    void lastFileChooserIsKeptAfterItFailed() {
        first.failing = true;
        second.failing = true;
        last.failing = true;
        assertThrows(FileChooserFailedException.class, () -> chooser.openFile("", null, null, null));
        last.failing = false;

        assertEquals("last", chooser.openFile("", null, null, null));
        assertEquals(1, first.calls);
        assertEquals(1, second.calls);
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
    void atLeastOneFileChooserIsRequired() {
        assertThrows(IllegalArgumentException.class, () -> new SafeFileChooser());
    }

    private static final class StubFileChooser implements FileChooser {
        private final String result;
        private boolean failing;
        private boolean cancelling;
        private int calls;

        StubFileChooser(String result) {
            this.result = result;
        }

        private String choose() {
            calls++;
            if (failing) {
                throw new FileChooserFailedException(result + " failed", null);
            }
            return cancelling ? null : result;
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

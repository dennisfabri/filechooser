package org.lisasp.swing.filechooser;

/**
 * Thrown by a {@link FileChooser} that cannot show its dialog.
 */
public class FileChooserFailedException extends RuntimeException {

    public FileChooserFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}

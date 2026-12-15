package org.lisasp.swing.filechooser;

/**
 * Thrown by a {@link FileChooser} that cannot show its dialog. This is a technical failure: {@link SafeFileChooser}
 * switches to the next file chooser.
 */
public class FileChooserFailedException extends FileChooserException {

    private static final long serialVersionUID = 1L;

    public FileChooserFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}

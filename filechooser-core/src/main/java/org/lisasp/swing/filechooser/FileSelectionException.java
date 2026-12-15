package org.lisasp.swing.filechooser;

/**
 * Thrown by a {@link FileChooser} whose dialog worked, but whose selection cannot be used (e.g. the selected file
 * cannot be accessed). This is a normal outcome the program has to handle: {@link SafeFileChooser} passes it on
 * without switching to another file chooser.
 */
public class FileSelectionException extends FileChooserException {

    private static final long serialVersionUID = 1L;

    public FileSelectionException(String message, Throwable cause) {
        super(message, cause);
    }
}

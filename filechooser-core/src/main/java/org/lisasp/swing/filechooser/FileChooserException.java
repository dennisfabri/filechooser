package org.lisasp.swing.filechooser;

/**
 * Base of the exceptions a {@link FileChooser} throws. Implementations translate their own exceptions into one of the
 * subclasses, so that no implementation-specific exceptions reach the calling code.
 */
public abstract class FileChooserException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected FileChooserException(String message, Throwable cause) {
        super(message, cause);
    }
}

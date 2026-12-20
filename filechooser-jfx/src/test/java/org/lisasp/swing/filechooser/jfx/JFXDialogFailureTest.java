package org.lisasp.swing.filechooser.jfx;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.FileChooserFailedException;

class JFXDialogFailureTest {

    private final LinkageError cause = new UnsatisfiedLinkError("dialog");

    private Frame parent;

    @BeforeEach
    void showParent() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        new FileChooserJFX();
        SwingUtilities.invokeAndWait(() -> {
            parent = new Frame();
            parent.setIconImage(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB));
            parent.setVisible(true);
        });
    }

    @AfterEach
    void disposeParent() throws Exception {
        if (parent != null) {
            SwingUtilities.invokeAndWait(parent::dispose);
        }
    }

    @Test
    void linkageErrorOfTheFileDialogIsWrapped() throws Exception {
        assertWrapped(new SynchronousJFXFileChooser(() -> {
            throw cause;
        })::showOpenDialog);
    }

    @Test
    void linkageErrorOfTheDirectoryDialogIsWrapped() throws Exception {
        assertWrapped(new SynchronousJFXDirectoryChooser(() -> {
            throw cause;
        })::showDialog);
    }

    private void assertWrapped(Consumer<Window> dialog) throws Exception {
        CompletableFuture<Throwable> result = new CompletableFuture<>();
        SwingUtilities.invokeLater(() -> {
            try {
                dialog.accept(parent);
                result.complete(null);
            } catch (Throwable e) {
                result.complete(e);
            }
        });

        Throwable failure = result.get(10, TimeUnit.SECONDS);
        assertInstanceOf(FileChooserFailedException.class, failure);
        assertSame(cause, failure.getCause());
    }
}

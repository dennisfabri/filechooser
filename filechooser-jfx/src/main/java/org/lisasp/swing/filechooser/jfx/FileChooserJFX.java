package org.lisasp.swing.filechooser.jfx;

import java.awt.Window;
import java.io.File;
import java.lang.System.Logger.Level;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.FileChooserFailedException;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

import javafx.application.Platform;
import javafx.stage.FileChooser.ExtensionFilter;

/**
 * JavaFX is started by the constructor, so that the first dialog opens without delay. Technical failures are thrown
 * as {@link FileChooserFailedException}.
 */
public class FileChooserJFX implements FileChooser {

    private static final System.Logger log = System.getLogger(FileChooserJFX.class.getName());

    private static final long STARTUP_TIMEOUT_SECONDS = 5;

    private static final List<String> JAVAFX_PACKAGES = List.of("javafx.", "com.sun.javafx.", "com.sun.glass.",
            "com.sun.prism.");

    private static boolean started;

    /**
     * Starts JavaFX unless it is running already.
     *
     * @throws FileChooserFailedException if JavaFX cannot be started
     */
    public FileChooserJFX() {
        startPlatform();
    }

    private static synchronized void startPlatform() {
        if (started) {
            return;
        }
        log.log(Level.DEBUG, "Starting JavaFX");
        long begin = System.nanoTime();
        start(onStarted -> {
            Platform.setImplicitExit(false);
            Platform.startup(onStarted);
        }, Duration.ofSeconds(STARTUP_TIMEOUT_SECONDS));
        started = true;
        log.log(Level.DEBUG, "JavaFX started in " + Duration.ofNanos(System.nanoTime() - begin).toMillis() + " ms");
    }

    /**
     * Runs the startup on its own thread: {@link Platform#startup} itself waits without a limit for the native toolkit
     * and the graphics device, so the timeout has to cover the call as well. The thread is a daemon, so that a startup
     * that never returns does not keep the application from exiting.
     *
     * @param startup starts JavaFX and runs the given callback once it is running
     */
    static void start(Consumer<Runnable> startup, Duration timeout) {
        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread thread = new Thread(() -> {
            try {
                startup.accept(finished::countDown);
            } catch (IllegalStateException alreadyRunning) {
                // Started elsewhere in this application
                finished.countDown();
            } catch (RuntimeException | Error e) {
                failure.set(e);
                finished.countDown();
            }
        }, "JavaFX startup");
        thread.setDaemon(true);
        thread.start();
        try {
            if (!finished.await(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw startupTimedOut(thread, timeout);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FileChooserFailedException("Interrupted while starting JavaFX", e);
        }
        if (failure.get() != null) {
            throw new FileChooserFailedException("JavaFX could not be started", failure.get());
        }
    }

    /** The suppressed exceptions show where the threads taking part in the startup are stuck. */
    private static FileChooserFailedException startupTimedOut(Thread startup, Duration timeout) {
        FileChooserFailedException exception = new FileChooserFailedException(
                "JavaFX did not start within " + timeout.toSeconds() + " seconds", null);
        Thread.getAllStackTraces().forEach((thread, stack) -> {
            if (thread == startup || Arrays.stream(stack).anyMatch(FileChooserJFX::isJavaFX)) {
                Throwable position = new Throwable("Thread \"" + thread.getName() + "\" " + thread.getState());
                position.setStackTrace(stack);
                exception.addSuppressed(position);
            }
        });
        return exception;
    }

    private static boolean isJavaFX(StackTraceElement frame) {
        return JAVAFX_PACKAGES.stream().anyMatch(frame.getClassName()::startsWith);
    }

    @Override
    public synchronized String[] openFiles(final String title, SimpleFileFilter[] ff, String dir, final Window parent) {
        List<File> files = createFileChooser(title, ff, dir).showOpenMultipleDialog(parent);

        if (files == null || files.isEmpty()) {
            return new String[0];
        }
        return files.stream().map(File::getAbsolutePath).toArray(String[]::new);
    }

    private ExtensionFilter[] getExtensionFilters(SimpleFileFilter[] ff) {
        if (ff == null || ff.length == 0) {
            return new ExtensionFilter[0];
        }
        return Arrays.stream(ff).map(this::getExtensionFilter).toArray(ExtensionFilter[]::new);
    }

    private ExtensionFilter getExtensionFilter(SimpleFileFilter f) {
        return new ExtensionFilter(f.getName(),
                Arrays.stream(f.getSuffixes()).map(fx -> "*" + fx).toArray(String[]::new));
    }

    @Override
    public synchronized String chooseDirectory(String dir, final Window parent) {
        SynchronousJFXDirectoryChooser chooser = new SynchronousJFXDirectoryChooser(() -> {
            javafx.stage.DirectoryChooser ch = new javafx.stage.DirectoryChooser();
            if (dir != null && !dir.isBlank()) {
                try {
                    ch.setInitialDirectory(new File(dir));
                } catch (Exception ex) {
                    log.log(Level.WARNING, "Cannot set the initial directory " + dir, ex);
                }
            }
            return ch;
        });

        File file = chooser.showDialog(parent);
        if (file == null) {
            return null;
        }
        return file.getAbsolutePath();
    }

    @Override
    public synchronized String openFile(final String title, SimpleFileFilter[] ff, String dir, final Window parent) {
        File file = createFileChooser(title, ff, dir).showOpenDialog(parent);

        if (file == null) {
            return null;
        }
        return file.getAbsolutePath();
    }

    @Override
    public synchronized String saveFile(final String title, SimpleFileFilter[] ff, String dir, final Window parent) {
        File file = createFileChooser(title, ff, dir).showSaveDialog(parent);        
        if (file == null) {
            return null;
        }
        return file.getAbsolutePath();
    }

    private SynchronousJFXFileChooser createFileChooser(final String title, SimpleFileFilter[] ff, String dir) {
        return new SynchronousJFXFileChooser(() -> {
            javafx.stage.FileChooser ch = new javafx.stage.FileChooser();
            if (title != null && !title.isBlank()) {
                ch.setTitle(title);
            }
            if (dir != null) {
                try {
                    ch.setInitialDirectory(new File(dir));
                } catch (Exception ex) {
                    log.log(Level.WARNING, "Cannot set the initial directory " + dir, ex);
                }
            }
            if (ff != null && ff.length > 0) {
                ch.getExtensionFilters().addAll(getExtensionFilters(ff));
            }
            return ch;
        });
    }
}
package org.lisasp.swing.filechooser.jfx;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.FileChooserFailedException;

class FileChooserJFXStartupTest {

    private static final Duration SHORT = Duration.ofMillis(100);
    private static final Duration LONG = Duration.ofSeconds(10);

    @Test
    void startupThatNeverReturnsFailsAfterTheTimeout() {
        assertTimeoutPreemptively(LONG, () -> assertThrows(FileChooserFailedException.class,
                () -> FileChooserJFX.start(onStarted -> waitForever(), SHORT)));
    }

    @Test
    void timeoutReportsWhereTheStartupIsStuck() {
        FileChooserFailedException e = assertThrows(FileChooserFailedException.class,
                () -> FileChooserJFX.start(onStarted -> waitForever(), SHORT));

        assertTrue(Arrays.stream(e.getSuppressed()).flatMap(s -> Arrays.stream(s.getStackTrace()))
                .anyMatch(frame -> frame.getMethodName().equals("waitForever")));
    }

    @Test
    void startupWithoutCallbackFailsAfterTheTimeout() {
        assertThrows(FileChooserFailedException.class, () -> FileChooserJFX.start(onStarted -> {
        }, SHORT));
    }

    @Test
    void failureKeepsItsCause() {
        UnsatisfiedLinkError cause = new UnsatisfiedLinkError("glass");

        FileChooserFailedException e = assertThrows(FileChooserFailedException.class,
                () -> FileChooserJFX.start(onStarted -> {
                    throw cause;
                }, LONG));

        assertSame(cause, e.getCause());
    }

    @Test
    void alreadyRunningIsNoFailure() {
        assertDoesNotThrow(() -> FileChooserJFX.start(onStarted -> {
            throw new IllegalStateException("Toolkit already initialized");
        }, LONG));
    }

    @Test
    void startsNormally() {
        assertDoesNotThrow(() -> FileChooserJFX.start(Runnable::run, LONG));
    }

    private static void waitForever() {
        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

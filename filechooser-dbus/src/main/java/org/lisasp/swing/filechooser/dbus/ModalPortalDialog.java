package org.lisasp.swing.filechooser.dbus;

import java.awt.Dialog.ModalityType;
import java.awt.GraphicsDevice.WindowTranslucency;
import java.awt.Window;
import java.lang.System.Logger.Level;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import org.freedesktop.dbus.DBusPath;
import org.freedesktop.dbus.connections.impl.DBusConnection;
import org.freedesktop.dbus.exceptions.DBusException;
import org.freedesktop.dbus.types.Variant;
import org.lisasp.swing.filechooser.dbus.portal.PortalRequest;

/**
 * Runs one portal request and waits for its Response signal. The dialog belongs to another process, so the Swing
 * application is blocked by an invisible modal dialog in the meantime.
 */
final class ModalPortalDialog implements PortalDialog {

    private static final System.Logger log = System.getLogger(ModalPortalDialog.class.getName());
    private static final AtomicLong tokenCounter = new AtomicLong();

    private final DBusConnection connection;

    ModalPortalDialog(DBusConnection connection) {
        this.connection = connection;
    }

    @Override
    public Optional<Map<String, Variant<?>>> show(Window parent, Request request) throws DBusException {
        String token = "filechooser" + tokenCounter.incrementAndGet();
        Set<String> requestPaths = ConcurrentHashMap.newKeySet();
        // The Response signal may arrive before the call returns the request path, so the path is predicted.
        requestPaths.add(requestPath(connection.getUniqueName(), token));

        CompletableFuture<PortalRequest.Response> response = new CompletableFuture<>();
        AutoCloseable registration = connection.addSigHandler(PortalRequest.Response.class, signal -> {
            if (requestPaths.contains(signal.getPath())) {
                response.complete(signal);
            }
        });
        try {
            DBusPath handle = request.start(X11ParentWindow.handleFor(parent), token);
            requestPaths.add(handle.getPath());
            PortalRequest.Response result = await(parent, response);
            return result.isSuccess() ? Optional.of(result.getResults()) : Optional.empty();
        } finally {
            close(registration);
        }
    }

    static String requestPath(String uniqueName, String token) {
        String sender = uniqueName.substring(1).replace('.', '_');
        return "/org/freedesktop/portal/desktop/request/" + sender + "/" + token;
    }

    private static PortalRequest.Response await(Window parent, CompletableFuture<PortalRequest.Response> response) {
        if (SwingUtilities.isEventDispatchThread()) {
            JDialog blocker = createBlocker(parent);
            response.whenComplete((r, e) -> SwingUtilities.invokeLater(blocker::dispose));
            blocker.setVisible(true);
        }
        return response.join();
    }

    private static JDialog createBlocker(Window parent) {
        JDialog blocker = new JDialog(parent, ModalityType.APPLICATION_MODAL);
        blocker.setUndecorated(true);
        blocker.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        blocker.setBounds(-100000, -100000, 1, 1);
        if (blocker.getGraphicsConfiguration().getDevice().isWindowTranslucencySupported(WindowTranslucency.TRANSLUCENT)) {
            blocker.setOpacity(0f);
        }
        return blocker;
    }

    private static void close(AutoCloseable registration) {
        try {
            registration.close();
        } catch (Exception e) {
            log.log(Level.DEBUG, "Cannot remove the portal signal handler", e);
        }
    }
}

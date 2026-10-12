package org.lisasp.swing.filechooser.dbus;

import java.awt.Window;
import java.io.IOException;
import java.lang.System.Logger.Level;
import java.util.function.Function;

import org.freedesktop.dbus.connections.impl.DBusConnection;
import org.freedesktop.dbus.connections.impl.DBusConnectionBuilder;
import org.freedesktop.dbus.exceptions.DBusException;
import org.freedesktop.dbus.exceptions.DBusExecutionException;
import org.freedesktop.dbus.interfaces.Properties;
import org.freedesktop.dbus.types.UInt32;
import org.lisasp.swing.filechooser.FileChooser;
import org.lisasp.swing.filechooser.FileChooserFailedException;
import org.lisasp.swing.filechooser.dbus.portal.PortalFileChooser;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

/**
 * Shows the file dialog of the desktop (e.g. Nautilus on GNOME) through the XDG Desktop Portal on D-Bus.
 * <p>
 * The portal is connected on the first request. If it is not available or a request fails, a
 * {@link FileChooserFailedException} is thrown.
 * <p>
 * https://flatpak.github.io/xdg-desktop-portal/docs/doc-org.freedesktop.portal.FileChooser.html
 */
public final class FileChooserDBus implements FileChooser {

    private static final System.Logger log = System.getLogger(FileChooserDBus.class.getName());

    /**
     * Version 3 added choosing directories.
     */
    private static final int MIN_PORTAL_VERSION = 3;

    /**
     * dbus-java retries connecting until this timeout, 10 seconds by default. A missing session bus would delay the
     * first dialog by that time.
     */
    private static final int CONNECT_TIMEOUT_MILLIS = 1000;

    record Portal(PortalFileChooser fileChooser, PortalDialog dialog) {
    }

    @FunctionalInterface
    interface PortalConnector {
        Portal connect() throws DBusException;
    }

    private final PortalConnector connector;
    private Portal portal;

    public FileChooserDBus() {
        this(FileChooserDBus::connect);
    }

    FileChooserDBus(PortalConnector connector) {
        this.connector = connector;
    }

    @Override
    public String[] openFiles(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return choose(parent,
                      fc -> (window, token) -> fc.OpenFile(window,
                                                           nonNull(title),
                                                           new PortalOptions(token).multiple()
                                                                                   .currentFolder(directory)
                                                                                   .filters(ff)
                                                                                   .toMap()),
                      Function.identity());
    }

    @Override
    public String openFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return choose(parent,
                      fc -> (window, token) -> fc.OpenFile(window,
                                                           nonNull(title),
                                                           new PortalOptions(token).currentFolder(directory)
                                                                                   .filters(ff)
                                                                                   .toMap()),
                      FileChooserDBus::first);
    }

    @Override
    public String saveFile(String title, SimpleFileFilter[] ff, String directory, Window parent) {
        return choose(parent,
                      fc -> (window, token) -> fc.SaveFile(window,
                                                           nonNull(title),
                                                           new PortalOptions(token).currentFolder(directory)
                                                                                   .filters(ff)
                                                                                   .toMap()),
                      FileChooserDBus::first);
    }

    @Override
    public String chooseDirectory(String directory, Window parent) {
        return choose(parent,
                      fc -> (window, token) -> fc.OpenFile(window,
                                                           "",
                                                           new PortalOptions(token).directory()
                                                                                   .currentFolder(directory)
                                                                                   .toMap()),
                      FileChooserDBus::first);
    }

    private <T> T choose(Window parent, Function<PortalFileChooser, PortalDialog.Request> request,
                         Function<String[], T> result) {
        try {
            Portal connected = portal();
            String[] paths = connected.dialog()
                                      .show(parent, request.apply(connected.fileChooser()))
                                      .map(PortalResults::paths)
                                      .orElse(new String[0]);
            return result.apply(paths);
        } catch (DBusException | DBusExecutionException e) {
            throw new FileChooserFailedException("File chooser portal failed", e);
        }
    }

    private synchronized Portal portal() throws DBusException {
        if (portal == null) {
            portal = connector.connect();
        }
        return portal;
    }

    private static Portal connect() throws DBusException {
        DBusConnection connection = DBusConnectionBuilder.forSessionBus()
                                                          .withShared(false)
                                                          .transportConfig()
                                                          .withTimeout(CONNECT_TIMEOUT_MILLIS)
                                                          .back()
                                                          .build();
        try {
            Properties properties = connection.getRemoteObject(PortalFileChooser.BUS_NAME,
                                                               PortalFileChooser.OBJECT_PATH,
                                                               Properties.class);
            UInt32 version = properties.Get(PortalFileChooser.INTERFACE, "version");
            if (version.intValue() < MIN_PORTAL_VERSION) {
                throw new DBusException("File chooser portal version " + version + " is too old");
            }
            PortalFileChooser fileChooser = connection.getRemoteObject(PortalFileChooser.BUS_NAME,
                                                                       PortalFileChooser.OBJECT_PATH,
                                                                       PortalFileChooser.class);
            return new Portal(fileChooser, new ModalPortalDialog(connection));
        } catch (DBusException | RuntimeException e) {
            close(connection);
            throw e;
        }
    }

    private static String first(String[] paths) {
        return paths.length == 0 ? null : paths[0];
    }

    private static String nonNull(String title) {
        return title == null ? "" : title;
    }

    private static void close(DBusConnection connection) {
        try {
            connection.close();
        } catch (IOException e) {
            log.log(Level.DEBUG, "Cannot close the D-Bus connection", e);
        }
    }
}

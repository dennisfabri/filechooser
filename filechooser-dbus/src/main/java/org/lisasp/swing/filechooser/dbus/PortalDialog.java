package org.lisasp.swing.filechooser.dbus;

import java.awt.Window;
import java.util.Map;
import java.util.Optional;

import org.freedesktop.dbus.DBusPath;
import org.freedesktop.dbus.exceptions.DBusException;
import org.freedesktop.dbus.types.Variant;

interface PortalDialog {

    @FunctionalInterface
    interface Request {
        DBusPath start(String parentWindow, String handleToken);
    }

    /**
     * @return the results of the request, or empty if the user cancelled the dialog
     */
    Optional<Map<String, Variant<?>>> show(Window parent, Request request) throws DBusException;
}

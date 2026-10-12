package org.lisasp.swing.filechooser.dbus.portal;

import java.util.Map;

import org.freedesktop.dbus.DBusPath;
import org.freedesktop.dbus.annotations.DBusInterfaceName;
import org.freedesktop.dbus.interfaces.DBusInterface;
import org.freedesktop.dbus.types.Variant;

/**
 * https://flatpak.github.io/xdg-desktop-portal/docs/doc-org.freedesktop.portal.FileChooser.html
 */
@DBusInterfaceName(PortalFileChooser.INTERFACE)
public interface PortalFileChooser extends DBusInterface {

    String BUS_NAME = "org.freedesktop.portal.Desktop";
    String OBJECT_PATH = "/org/freedesktop/portal/desktop";
    String INTERFACE = "org.freedesktop.portal.FileChooser";

    DBusPath OpenFile(String parentWindow, String title, Map<String, Variant<?>> options);

    DBusPath SaveFile(String parentWindow, String title, Map<String, Variant<?>> options);
}

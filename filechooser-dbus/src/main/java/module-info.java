module org.lisasp.swing.filechooser.dbus {
    exports org.lisasp.swing.filechooser.dbus;
    opens org.lisasp.swing.filechooser.dbus.portal to org.freedesktop.dbus;

    requires transitive org.lisasp.swing.filechooser;
    requires transitive java.desktop;
    requires org.freedesktop.dbus;
    requires org.freedesktop.dbus.transport.jre;
}

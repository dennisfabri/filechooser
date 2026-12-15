module org.lisasp.swing.filechooser.platform {
    exports org.lisasp.swing.filechooser.platform;

    requires transitive org.lisasp.swing.filechooser;
    requires org.lisasp.swing.filechooser.jfx;
    requires org.lisasp.swing.filechooser.dbus;
    requires org.lisasp.swing.filechooser.awt;
    requires org.lisasp.swing.filechooser.swing;
}

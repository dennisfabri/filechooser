package org.lisasp.swing.filechooser.dbus;

import java.awt.Component;
import java.awt.Window;
import java.lang.System.Logger.Level;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The portal attaches its dialog to the parent given as "x11:&lt;XID&gt;". AWT has no public API for the XID, so it is
 * read from the internal X11 peer. This requires
 * {@code --add-exports java.desktop/sun.awt=ALL-UNNAMED --add-exports java.desktop/sun.awt.X11=ALL-UNNAMED}; without
 * it the dialog is shown without a parent.
 */
final class X11ParentWindow {

    private static final System.Logger log = System.getLogger(X11ParentWindow.class.getName());
    private static final AtomicBoolean warned = new AtomicBoolean();

    private X11ParentWindow() {
    }

    static String handleFor(Window window) {
        if (window == null || !window.isDisplayable()) {
            return "";
        }
        try {
            Object accessor = Class.forName("sun.awt.AWTAccessor").getMethod("getComponentAccessor").invoke(null);
            Object peer = Class.forName("sun.awt.AWTAccessor$ComponentAccessor")
                               .getMethod("getPeer", Component.class)
                               .invoke(accessor, window);
            Class<?> x11Window = Class.forName("sun.awt.X11.XBaseWindow");
            if (!x11Window.isInstance(peer)) {
                return "";
            }
            long xid = (long) x11Window.getMethod("getWindow").invoke(peer);
            return "x11:" + Long.toHexString(xid);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!warned.getAndSet(true)) {
                log.log(Level.WARNING, "Cannot determine the X11 window of the file dialog parent: {0}", e.getMessage());
            }
            return "";
        }
    }
}

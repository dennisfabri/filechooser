package org.lisasp.swing.filechooser.dbus.portal;

import org.freedesktop.dbus.Struct;
import org.freedesktop.dbus.annotations.Position;
import org.freedesktop.dbus.types.UInt32;

public final class PortalFilterRule extends Struct {

    private static final UInt32 GLOB = new UInt32(0);

    @Position(0)
    private final UInt32 type;
    @Position(1)
    private final String pattern;

    public PortalFilterRule(UInt32 type, String pattern) {
        this.type = type;
        this.pattern = pattern;
    }

    public static PortalFilterRule glob(String pattern) {
        return new PortalFilterRule(GLOB, pattern);
    }

    public UInt32 getType() {
        return type;
    }

    public String getPattern() {
        return pattern;
    }
}

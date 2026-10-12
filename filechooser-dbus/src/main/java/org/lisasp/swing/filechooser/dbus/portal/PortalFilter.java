package org.lisasp.swing.filechooser.dbus.portal;

import java.util.List;

import org.freedesktop.dbus.Struct;
import org.freedesktop.dbus.annotations.Position;

public final class PortalFilter extends Struct {

    public static final String SIGNATURE = "(sa(us))";

    @Position(0)
    private final String name;
    @Position(1)
    private final List<PortalFilterRule> rules;

    public PortalFilter(String name, List<PortalFilterRule> rules) {
        this.name = name;
        this.rules = rules;
    }

    public String getName() {
        return name;
    }

    public List<PortalFilterRule> getRules() {
        return rules;
    }
}

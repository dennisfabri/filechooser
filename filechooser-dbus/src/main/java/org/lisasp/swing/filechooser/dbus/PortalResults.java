package org.lisasp.swing.filechooser.dbus;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.freedesktop.dbus.types.Variant;

final class PortalResults {

    private PortalResults() {
    }

    static String[] paths(Map<String, Variant<?>> results) {
        Variant<?> uris = results.get("uris");
        if (uris == null || !(uris.getValue() instanceof List<?> list)) {
            return new String[0];
        }
        return list.stream().map(uri -> Path.of(URI.create(uri.toString())).toString()).toArray(String[]::new);
    }
}

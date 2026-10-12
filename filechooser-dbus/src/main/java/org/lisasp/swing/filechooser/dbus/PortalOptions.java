package org.lisasp.swing.filechooser.dbus;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.freedesktop.dbus.types.Variant;
import org.lisasp.swing.filechooser.dbus.portal.PortalFilter;
import org.lisasp.swing.filechooser.dbus.portal.PortalFilterRule;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

final class PortalOptions {

    private final Map<String, Variant<?>> options = new HashMap<>();

    PortalOptions(String handleToken) {
        options.put("handle_token", new Variant<>(handleToken));
        options.put("modal", new Variant<>(true));
    }

    PortalOptions multiple() {
        options.put("multiple", new Variant<>(true));
        return this;
    }

    PortalOptions directory() {
        options.put("directory", new Variant<>(true));
        return this;
    }

    PortalOptions currentFolder(String directory) {
        if (directory != null && !directory.isBlank()) {
            byte[] path = directory.getBytes(StandardCharsets.UTF_8);
            // The portal expects a NUL-terminated byte string.
            options.put("current_folder", new Variant<>(Arrays.copyOf(path, path.length + 1)));
        }
        return this;
    }

    PortalOptions filters(SimpleFileFilter[] filters) {
        if (filters == null) {
            return this;
        }
        List<PortalFilter> portalFilters = Arrays.stream(filters)
                                                 .filter(f -> f != null && f.getSuffixes().length > 0)
                                                 .map(PortalOptions::toPortalFilter)
                                                 .toList();
        if (!portalFilters.isEmpty()) {
            options.put("filters", new Variant<>(portalFilters, "a" + PortalFilter.SIGNATURE));
            options.put("current_filter", new Variant<>(portalFilters.getFirst(), PortalFilter.SIGNATURE));
        }
        return this;
    }

    Map<String, Variant<?>> toMap() {
        return Map.copyOf(options);
    }

    private static PortalFilter toPortalFilter(SimpleFileFilter filter) {
        return new PortalFilter(filter.getName(),
                                Arrays.stream(filter.getSuffixes())
                                      .map(suffix -> PortalFilterRule.glob(caseInsensitiveGlob(suffix)))
                                      .toList());
    }

    static String caseInsensitiveGlob(String suffix) {
        StringBuilder glob = new StringBuilder("*");
        for (char c : suffix.toCharArray()) {
            char lower = Character.toLowerCase(c);
            char upper = Character.toUpperCase(c);
            if (lower == upper) {
                glob.append(c);
            } else {
                glob.append('[').append(lower).append(upper).append(']');
            }
        }
        return glob.toString();
    }
}

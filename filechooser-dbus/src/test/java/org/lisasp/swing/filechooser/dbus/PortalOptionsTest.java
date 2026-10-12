package org.lisasp.swing.filechooser.dbus;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.freedesktop.dbus.types.Variant;
import org.junit.jupiter.api.Test;
import org.lisasp.swing.filechooser.dbus.portal.PortalFilter;
import org.lisasp.swing.filechooser.dbus.portal.PortalFilterRule;
import org.lisasp.swing.filechooser.filefilter.SimpleFileFilter;

class PortalOptionsTest {

    @Test
    void globMatchesSuffixIgnoringCase() {
        assertEquals("*.[wW][kK]", PortalOptions.caseInsensitiveGlob(".wk"));
    }

    @Test
    void globKeepsCharactersWithoutCase() {
        assertEquals("*.[xX][lL][sS]2", PortalOptions.caseInsensitiveGlob(".xls2"));
    }

    @Test
    void filtersBecomeNamedPortalFiltersAndFirstIsPreselected() {
        Map<String, Variant<?>> options = new PortalOptions("t")
                .filters(new SimpleFileFilter[] { new SimpleFileFilter("Wettkampf", "wk"),
                                                  new SimpleFileFilter("Tabelle", "xls", "xlsx") })
                .toMap();

        assertEquals("a(sa(us))", options.get("filters").getSig());
        @SuppressWarnings("unchecked")
        List<PortalFilter> filters = (List<PortalFilter>) options.get("filters").getValue();
        assertEquals(List.of("Wettkampf", "Tabelle"), filters.stream().map(PortalFilter::getName).toList());
        assertEquals(List.of("*.[xX][lL][sS]", "*.[xX][lL][sS][xX]"),
                     filters.get(1).getRules().stream().map(PortalFilterRule::getPattern).toList());

        assertEquals("(sa(us))", options.get("current_filter").getSig());
        assertEquals("Wettkampf", ((PortalFilter) options.get("current_filter").getValue()).getName());
    }

    @Test
    void filtersWithoutSuffixesAreSkipped() {
        Map<String, Variant<?>> options = new PortalOptions("t").filters(new SimpleFileFilter[] {
                new SimpleFileFilter("Nichts") }).toMap();

        assertFalse(options.containsKey("filters"));
        assertFalse(options.containsKey("current_filter"));
    }

    @Test
    void currentFolderIsNulTerminated() {
        Map<String, Variant<?>> options = new PortalOptions("t").currentFolder("/home/ä").toMap();

        byte[] expected = "/home/ä\0".getBytes(StandardCharsets.UTF_8);
        assertEquals("ay", options.get("current_folder").getSig());
        assertArrayEquals(expected, (byte[]) options.get("current_folder").getValue());
    }

    @Test
    void blankFolderIsOmitted() {
        assertFalse(new PortalOptions("t").currentFolder(" ").toMap().containsKey("current_folder"));
    }

    @Test
    void requestIsModalAndCarriesToken() {
        Map<String, Variant<?>> options = new PortalOptions("token1").toMap();

        assertEquals("token1", options.get("handle_token").getValue());
        assertEquals(true, options.get("modal").getValue());
    }
}

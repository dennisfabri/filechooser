package org.lisasp.swing.filechooser.dbus;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.freedesktop.dbus.types.Variant;
import org.junit.jupiter.api.Test;

class PortalResultsTest {

    @Test
    void fileUrisBecomeDecodedPaths() {
        Map<String, Variant<?>> results = Map.of("uris", new Variant<>(List.of("file:///home/test/Mein%20Wettkampf.wk",
                                                                               "file:///tmp/%C3%A4.wk"),
                                                                       "as"));

        assertArrayEquals(new String[] { "/home/test/Mein Wettkampf.wk", "/tmp/ä.wk" }, PortalResults.paths(results));
    }

    @Test
    void missingUrisMeanNoFiles() {
        assertEquals(0, PortalResults.paths(Map.of()).length);
    }
}

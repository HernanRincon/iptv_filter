package iptv_filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iptv_filter.dto.FilterConfigDto;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void parsesDefaultAndCustomCliArguments() {
        FilterConfigDto defaults = Main.parseArgs(new String[0]);
        assertEquals(Main.DEFAULT_CSV_RESOURCE, defaults.csvSource());
        assertTrue(defaults.fromClasspath());
        assertTrue(defaults.outputPath().toString().replace('\\', '/')
                .endsWith("src/main/resources/output_file/canales_filtrados.m3u"));
        assertTrue(defaults.availableChannelsOutputPath().toString().replace('\\', '/')
                .endsWith("src/main/resources/output_file/canales_disponibles_iptv.csv"));
        assertEquals(Optional.empty(), defaults.localM3uOverride());

        FilterConfigDto custom = Main.parseArgs(new String[] {
                "--csv", "/tmp/custom.csv",
                "--output=/tmp/out.m3u8",
                "-s", "/tmp/master.m3u"
        });
        assertEquals("/tmp/custom.csv", custom.csvSource());
        assertFalse(custom.fromClasspath());
        assertEquals(Path.of("/tmp/out.m3u8"), custom.outputPath());
        assertEquals(Path.of("/tmp/canales_disponibles_iptv.csv"), custom.availableChannelsOutputPath());
        assertEquals(Optional.of("/tmp/master.m3u"), custom.localM3uOverride());
    }
}

package iptv_filter.model.writer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Utf8CsvAvailableChannelsWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void writesSingleColumnUtf8CsvWithChannelNamesOnly() throws IOException {
        Path output = tempDir.resolve("output_file/canales_disponibles_iptv.csv");
        Utf8CsvAvailableChannelsWriter writer = new Utf8CsvAvailableChannelsWriter();

        writer.write(output, List.of("Caracol TV", "Señal Colombia", "Canal, Demo \"HD\""));

        String content = Files.readString(output, StandardCharsets.UTF_8);
        String expected = """
                Canal
                Caracol TV
                Señal Colombia
                "Canal, Demo ""HD\"""
                """;
        assertEquals(expected, content);
    }
}

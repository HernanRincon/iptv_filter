package iptv_filter.model.writer;

import iptv_filter.model.AvailableChannelsWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Objects;

/**
 * Writes available IPTV channel names into a single-column UTF-8 CSV file.
 */
public final class Utf8CsvAvailableChannelsWriter implements AvailableChannelsWriter {

    private static final String HEADER = "Canal";

    @Override
    public void write(Path outputPath, Collection<String> channelNames) throws IOException {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Objects.requireNonNull(channelNames, "channelNames must not be null");

        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (String channelName : channelNames) {
            if (channelName != null && !channelName.isBlank()) {
                sb.append(escapeCsv(channelName.trim())).append('\n');
            }
        }
        Files.writeString(outputPath, sb.toString(), StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value.indexOf(',') < 0 && value.indexOf('"') < 0
                && value.indexOf('\n') < 0 && value.indexOf('\r') < 0) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}

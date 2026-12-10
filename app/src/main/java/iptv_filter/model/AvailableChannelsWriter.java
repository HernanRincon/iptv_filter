package iptv_filter.model;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

/**
 * Contract for exporting available IPTV channel names into a CSV file.
 */
public interface AvailableChannelsWriter {
    void write(Path outputPath, Collection<String> channelNames) throws IOException;
}

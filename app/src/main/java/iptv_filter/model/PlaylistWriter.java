package iptv_filter.model;

import iptv_filter.dto.FilteredChannelDto;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Contract for persisting filtered channels into a playlist file.
 */
public interface PlaylistWriter {
    void write(Path outputPath, List<FilteredChannelDto> channels) throws IOException;
}

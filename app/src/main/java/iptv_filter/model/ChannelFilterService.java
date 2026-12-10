package iptv_filter.model;

import iptv_filter.dto.FilterReportDto;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Application service contract (Facade) for filtering IPTV playlists.
 */
public interface ChannelFilterService {
    void addProgressListener(FilterProgressListener listener);

    FilterReportDto filterAndExport(Path outputPath, Path availableChannelsCsvPath) throws IOException;
}

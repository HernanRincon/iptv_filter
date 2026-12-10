package iptv_filter.dto;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * DTO containing execution summary metrics and matched/unmatched results.
 */
public record FilterReportDto(
        Path outputPath,
        Path availableChannelsCsvPath,
        int totalRequested,
        int totalAvailableInPlaylists,
        List<FilteredChannelDto> matchedChannels,
        List<String> unmatchedChannelNames,
        List<String> warnings
) {
    public FilterReportDto {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Objects.requireNonNull(availableChannelsCsvPath, "availableChannelsCsvPath must not be null");
        matchedChannels = List.copyOf(Objects.requireNonNull(matchedChannels));
        unmatchedChannelNames = List.copyOf(Objects.requireNonNull(unmatchedChannelNames));
        warnings = List.copyOf(Objects.requireNonNull(warnings));
    }

    public int totalMatched() {
        return matchedChannels.size();
    }
}

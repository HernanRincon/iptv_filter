package iptv_filter.dto;

import java.util.Objects;

/**
 * DTO representing a resolved IPTV channel ready to be formatted in the output M3U playlist.
 */
public record FilteredChannelDto(
        String channelName,
        String tvgName,
        String groupTitle,
        String streamUrl
) {
    public FilteredChannelDto {
        Objects.requireNonNull(channelName, "channelName must not be null");
        Objects.requireNonNull(streamUrl, "streamUrl must not be null");
        channelName = channelName.trim();
        tvgName = (tvgName == null || tvgName.isBlank()) ? channelName : tvgName.trim();
        groupTitle = (groupTitle == null || groupTitle.isBlank()) ? "General" : groupTitle.trim();
        streamUrl = streamUrl.trim();
        if (!streamUrl.startsWith("http://") && !streamUrl.startsWith("https://")) {
            throw new IllegalArgumentException("streamUrl must start with http:// or https://: " + streamUrl);
        }
    }
}

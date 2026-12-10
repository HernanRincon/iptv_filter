package iptv_filter.dto;

import java.util.Objects;

/**
 * DTO representing a single parsed entry from a source M3U playlist.
 */
public record M3uEntryDto(
        String displayName,
        String tvgName,
        String tvgId,
        String tvgLogo,
        String groupTitle,
        String streamUrl
) {
    public M3uEntryDto {
        displayName = valueOrEmpty(displayName);
        tvgName = valueOrEmpty(tvgName);
        tvgId = valueOrEmpty(tvgId);
        tvgLogo = valueOrEmpty(tvgLogo);
        groupTitle = valueOrEmpty(groupTitle);
        Objects.requireNonNull(streamUrl, "streamUrl must not be null");
        streamUrl = streamUrl.trim();
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}

package iptv_filter.view;

import iptv_filter.dto.FilterReportDto;

/**
 * MVC View contract for rendering IPTV filtering progress, results, and errors.
 */
public interface FilterView {
    void showStart(String csvSource, String outputPath);

    void showPlaylistLoading(String source);

    void showWarning(String message);

    void showChannelMatched(String channelName, String streamUrl);

    void showChannelNotFound(String channelName);

    void showReport(FilterReportDto report);

    void showError(String message, Throwable cause);
}

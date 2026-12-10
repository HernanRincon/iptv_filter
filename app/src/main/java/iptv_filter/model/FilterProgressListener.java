package iptv_filter.model;

/**
 * GoF Observer interface for receiving progress notifications during IPTV filtering.
 */
public interface FilterProgressListener {
    default void onPlaylistLoading(String source) {}

    default void onPlaylistWarning(String source, String message) {}

    default void onChannelMatched(String channelName, String streamUrl) {}

    default void onChannelNotFound(String channelName) {}
}

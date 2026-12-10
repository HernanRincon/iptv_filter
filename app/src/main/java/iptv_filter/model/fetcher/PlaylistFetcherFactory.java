package iptv_filter.model.fetcher;

import iptv_filter.model.PlaylistFetcher;

/**
 * GoF Factory for constructing a cached {@link PlaylistFetcher} supporting HTTP and local files.
 */
public final class PlaylistFetcherFactory {

    private PlaylistFetcherFactory() {
    }

    public static PlaylistFetcher createDefault() {
        PlaylistFetcher httpFetcher = new HttpPlaylistFetcher();
        PlaylistFetcher fileFetcher = new FilePlaylistFetcher();
        PlaylistFetcher router = source -> {
            if (source.startsWith("http://") || source.startsWith("https://")) {
                return httpFetcher.fetch(source);
            }
            return fileFetcher.fetch(source);
        };
        return new CachingPlaylistFetcher(router);
    }
}

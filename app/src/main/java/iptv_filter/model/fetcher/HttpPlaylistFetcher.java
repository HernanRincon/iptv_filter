package iptv_filter.model.fetcher;

import iptv_filter.model.PlaylistFetcher;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Fetches M3U playlists over HTTP/HTTPS using Java's standard {@link HttpClient}.
 */
public final class HttpPlaylistFetcher implements PlaylistFetcher {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    private final HttpClient httpClient;
    private final Duration requestTimeout;

    public HttpPlaylistFetcher() {
        this(
                HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .connectTimeout(DEFAULT_TIMEOUT)
                        .build(),
                DEFAULT_TIMEOUT
        );
    }

    public HttpPlaylistFetcher(HttpClient httpClient, Duration requestTimeout) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
        this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout must not be null");
    }

    @Override
    public String fetch(String source) throws IOException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(source))
                .timeout(requestTimeout)
                .header("User-Agent", "iptv-filter/1.0")
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException("HTTP " + response.statusCode() + " fetching playlist: " + source);
            }
            return response.body();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while fetching playlist: " + source, ex);
        }
    }
}

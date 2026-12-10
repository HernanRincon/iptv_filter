package iptv_filter.model.service;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.FilterReportDto;
import iptv_filter.dto.FilteredChannelDto;
import iptv_filter.dto.M3uEntryDto;
import iptv_filter.model.AvailableChannelsWriter;
import iptv_filter.model.ChannelFilterService;
import iptv_filter.model.ChannelMatchingStrategy;
import iptv_filter.model.ChannelRequestRepository;
import iptv_filter.model.FilterProgressListener;
import iptv_filter.model.PlaylistFetcher;
import iptv_filter.model.PlaylistSourceResolver;
import iptv_filter.model.PlaylistWriter;
import iptv_filter.model.parser.M3uPlaylistParser;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * GoF Facade coordinating CSV loading, prioritized playlist resolution, channel matching,
 * M3U export, and available-channel CSV export.
 */
public final class IptvFilterService implements ChannelFilterService {

    private final ChannelRequestRepository repository;
    private final PlaylistFetcher fetcher;
    private final PlaylistSourceResolver sourceResolver;
    private final M3uPlaylistParser playlistParser;
    private final ChannelMatchingStrategy matchingStrategy;
    private final PlaylistWriter playlistWriter;
    private final AvailableChannelsWriter availableChannelsWriter;
    private final List<FilterProgressListener> listeners = new CopyOnWriteArrayList<>();

    public IptvFilterService(
            ChannelRequestRepository repository,
            PlaylistFetcher fetcher,
            PlaylistSourceResolver sourceResolver,
            M3uPlaylistParser playlistParser,
            ChannelMatchingStrategy matchingStrategy,
            PlaylistWriter playlistWriter,
            AvailableChannelsWriter availableChannelsWriter
    ) {
        this.repository = Objects.requireNonNull(repository);
        this.fetcher = Objects.requireNonNull(fetcher);
        this.sourceResolver = Objects.requireNonNull(sourceResolver);
        this.playlistParser = Objects.requireNonNull(playlistParser);
        this.matchingStrategy = Objects.requireNonNull(matchingStrategy);
        this.playlistWriter = Objects.requireNonNull(playlistWriter);
        this.availableChannelsWriter = Objects.requireNonNull(availableChannelsWriter);
    }

    @Override
    public void addProgressListener(FilterProgressListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    @Override
    public FilterReportDto filterAndExport(Path outputPath, Path availableChannelsCsvPath) throws IOException {
        Objects.requireNonNull(outputPath, "outputPath must not be null");
        Objects.requireNonNull(availableChannelsCsvPath, "availableChannelsCsvPath must not be null");
        List<ChannelRequestDto> requests = repository.loadAll();
        Map<String, List<M3uEntryDto>> parsedPlaylists = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();
        List<FilteredChannelDto> matched = new ArrayList<>();
        List<String> unmatched = new ArrayList<>();

        for (ChannelRequestDto request : requests) {
            Optional<M3uEntryDto> entry = findEntry(request, parsedPlaylists, warnings);
            if (entry.isPresent()) {
                FilteredChannelDto dto = toFilteredChannel(request, entry.get());
                matched.add(dto);
                notifyMatched(dto);
            } else {
                unmatched.add(request.channelName());
                notifyNotFound(request.channelName());
            }
        }

        Set<String> availableChannelNames = collectAvailableChannelNames(parsedPlaylists);
        playlistWriter.write(outputPath, matched);
        availableChannelsWriter.write(availableChannelsCsvPath, availableChannelNames);

        return new FilterReportDto(
                outputPath,
                availableChannelsCsvPath,
                requests.size(),
                availableChannelNames.size(),
                matched,
                unmatched,
                warnings
        );
    }

    private Set<String> collectAvailableChannelNames(Map<String, List<M3uEntryDto>> parsedPlaylists) {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (List<M3uEntryDto> entries : parsedPlaylists.values()) {
            for (M3uEntryDto entry : entries) {
                String name = !entry.displayName().isBlank() ? entry.displayName() : entry.tvgName();
                if (!name.isBlank()) {
                    names.add(name);
                }
            }
        }
        return names;
    }

    private Optional<M3uEntryDto> findEntry(
            ChannelRequestDto request,
            Map<String, List<M3uEntryDto>> parsedPlaylists,
            List<String> warnings
    ) {
        for (String source : sourceResolver.resolveSources(request)) {
            if (source == null || source.isBlank()) {
                continue;
            }
            List<M3uEntryDto> candidates = getOrLoadPlaylist(source, parsedPlaylists, warnings);
            Optional<M3uEntryDto> match = matchingStrategy.findMatch(request, candidates);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    private List<M3uEntryDto> getOrLoadPlaylist(
            String source,
            Map<String, List<M3uEntryDto>> parsedPlaylists,
            List<String> warnings
    ) {
        List<M3uEntryDto> cached = parsedPlaylists.get(source);
        if (cached != null) {
            return cached;
        }
        notifyLoading(source);
        try {
            String content = fetcher.fetch(source);
            List<M3uEntryDto> parsed = playlistParser.parse(content);
            parsedPlaylists.put(source, parsed);
            return parsed;
        } catch (IOException ex) {
            String warning = "No se pudo cargar la fuente '" + source + "': " + ex.getMessage();
            warnings.add(warning);
            parsedPlaylists.put(source, List.of());
            notifyWarning(source, ex.getMessage());
            return List.of();
        }
    }

    private FilteredChannelDto toFilteredChannel(ChannelRequestDto request, M3uEntryDto entry) {
        String groupTitle = !request.category().isBlank()
                ? request.category()
                : entry.groupTitle();
        return new FilteredChannelDto(
                request.channelName(),
                request.channelName(),
                groupTitle,
                entry.streamUrl()
        );
    }

    private void notifyLoading(String source) {
        listeners.forEach(listener -> listener.onPlaylistLoading(source));
    }

    private void notifyWarning(String source, String message) {
        listeners.forEach(listener -> listener.onPlaylistWarning(source, message));
    }

    private void notifyMatched(FilteredChannelDto channel) {
        listeners.forEach(listener -> listener.onChannelMatched(channel.channelName(), channel.streamUrl()));
    }

    private void notifyNotFound(String channelName) {
        listeners.forEach(listener -> listener.onChannelNotFound(channelName));
    }
}

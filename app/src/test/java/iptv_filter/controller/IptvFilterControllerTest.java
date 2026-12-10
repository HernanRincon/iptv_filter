package iptv_filter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.dto.FilterConfigDto;
import iptv_filter.model.ChannelFilterService;
import iptv_filter.model.ChannelRequestRepository;
import iptv_filter.model.PlaylistFetcher;
import iptv_filter.model.PlaylistSourceResolver;
import iptv_filter.model.fetcher.CachingPlaylistFetcher;
import iptv_filter.model.parser.M3uPlaylistParser;
import iptv_filter.model.service.IptvFilterService;
import iptv_filter.model.strategy.CompositeChannelMatchingStrategy;
import iptv_filter.model.writer.Utf8CsvAvailableChannelsWriter;
import iptv_filter.model.writer.Utf8M3uPlaylistWriter;
import iptv_filter.view.ConsoleFilterView;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IptvFilterControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void executesMvcPipelineExportsM3uAndAvailableChannelsCsv() throws Exception {
        ChannelRequestRepository repository = () -> List.of(
                new ChannelRequestDto("Caracol TV", "Colombia", "Colombia", "https://src/co.m3u", ""),
                new ChannelRequestDto("Win Sports", "Colombia", "Deportes", "https://src/co.m3u", ""),
                new ChannelRequestDto("Canal Inexistente", "Colombia", "Otros", "https://src/co.m3u", "")
        );

        AtomicInteger fetchCalls = new AtomicInteger(0);
        PlaylistFetcher delegateFetcher = source -> {
            fetchCalls.incrementAndGet();
            return """
                    #EXTM3U
                    #EXTINF:-1 tvg-name="Caracol TV" group-title="General",Caracol TV (1080p)
                    https://stream.test/caracol.m3u8
                    #EXTINF:-1 tvg-name="Win Sports" group-title="Sports",Win Sports
                    https://stream.test/winsports.m3u8
                    #EXTINF:-1 tvg-name="Canal Extra" group-title="News",Canal Extra
                    https://stream.test/extra.m3u8
                    """;
        };
        PlaylistFetcher cachedFetcher = new CachingPlaylistFetcher(delegateFetcher);
        PlaylistSourceResolver singleSourceResolver = req -> List.of(req.sourcePlaylistUrl());

        ChannelFilterService service = new IptvFilterService(
                repository,
                cachedFetcher,
                singleSourceResolver,
                new M3uPlaylistParser(),
                CompositeChannelMatchingStrategy.defaultStrategy(),
                new Utf8M3uPlaylistWriter(),
                new Utf8CsvAvailableChannelsWriter()
        );

        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        ConsoleFilterView view = new ConsoleFilterView(
                new PrintStream(outBuffer, true, StandardCharsets.UTF_8),
                new PrintStream(errBuffer, true, StandardCharsets.UTF_8)
        );
        IptvFilterController controller = new IptvFilterController(service, view);

        Path outputM3u = tempDir.resolve("canales_filtrados.m3u");
        Path availableCsv = tempDir.resolve("canales_disponibles_iptv.csv");
        int exitCode = controller.execute(new FilterConfigDto(
                "test.csv",
                false,
                outputM3u,
                availableCsv,
                Optional.empty()
        ));

        assertEquals(0, exitCode);
        assertEquals(1, fetchCalls.get());
        assertEquals("", errBuffer.toString(StandardCharsets.UTF_8));

        String m3uContent = Files.readString(outputM3u, StandardCharsets.UTF_8);
        assertTrue(m3uContent.startsWith("#EXTM3U\n"));
        assertTrue(m3uContent.contains("#EXTINF:-1 tvg-name=\"Caracol TV\" group-title=\"Colombia\",Caracol TV\nhttps://stream.test/caracol.m3u8\n"));
        assertTrue(m3uContent.contains("#EXTINF:-1 tvg-name=\"Win Sports\" group-title=\"Deportes\",Win Sports\nhttps://stream.test/winsports.m3u8\n"));

        String csvContent = Files.readString(availableCsv, StandardCharsets.UTF_8);
        assertEquals("""
                Canal
                Canal Extra
                Caracol TV (1080p)
                Win Sports
                """, csvContent);

        String consoleText = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(consoleText.contains("Canales solicitados    : 3"));
        assertTrue(consoleText.contains("Canales incluidos      : 2"));
        assertTrue(consoleText.contains("Canales sin enlace     : 1"));
        assertTrue(consoleText.contains("Canales disponibles    : 3"));
    }
}

package iptv_filter.model.repository;

import iptv_filter.dto.ChannelRequestDto;
import iptv_filter.model.ChannelRequestRepository;
import iptv_filter.model.parser.Rfc4180CsvLineParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Loads channel requests from a UTF-8 CSV file where column 0 holds the desired channel name.
 */
public final class CsvChannelRequestRepository implements ChannelRequestRepository {

    private static final String UTF8_BOM = "\uFEFF";

    private final Supplier<InputStream> streamSupplier;
    private final String sourceDescription;
    private final Rfc4180CsvLineParser lineParser;

    private CsvChannelRequestRepository(
            Supplier<InputStream> streamSupplier,
            String sourceDescription,
            Rfc4180CsvLineParser lineParser
    ) {
        this.streamSupplier = Objects.requireNonNull(streamSupplier);
        this.sourceDescription = Objects.requireNonNull(sourceDescription);
        this.lineParser = Objects.requireNonNull(lineParser);
    }

    public static CsvChannelRequestRepository fromClasspath(String resourceName) {
        String normalized = resourceName.startsWith("/") ? resourceName : "/" + resourceName;
        return new CsvChannelRequestRepository(
                () -> CsvChannelRequestRepository.class.getResourceAsStream(normalized),
                "classpath:" + normalized,
                new Rfc4180CsvLineParser()
        );
    }

    public static CsvChannelRequestRepository fromFile(Path csvPath) {
        Objects.requireNonNull(csvPath, "csvPath must not be null");
        return new CsvChannelRequestRepository(
                () -> openFileUnchecked(csvPath),
                csvPath.toString(),
                new Rfc4180CsvLineParser()
        );
    }

    @Override
    public List<ChannelRequestDto> loadAll() throws IOException {
        try (InputStream input = openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return parseLines(reader);
        }
    }

    private InputStream openStream() throws IOException {
        try {
            InputStream stream = streamSupplier.get();
            if (stream == null) {
                throw new IOException("CSV resource not found: " + sourceDescription);
            }
            return stream;
        } catch (UncheckedIOExceptionWrapper ex) {
            throw ex.cause;
        }
    }

    private List<ChannelRequestDto> parseLines(BufferedReader reader) throws IOException {
        List<ChannelRequestDto> requests = new ArrayList<>();
        boolean headerConsumed = false;
        String rawLine;
        while ((rawLine = reader.readLine()) != null) {
            String line = stripBom(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (!headerConsumed) {
                headerConsumed = true;
                continue;
            }
            List<String> columns = lineParser.parse(line);
            if (columns.isEmpty() || columns.get(0).isBlank()) {
                continue;
            }
            requests.add(toDto(columns));
        }
        return List.copyOf(requests);
    }

    private ChannelRequestDto toDto(List<String> columns) {
        return new ChannelRequestDto(
                columnAt(columns, 0),
                columnAt(columns, 1),
                columnAt(columns, 2),
                columnAt(columns, 3),
                columnAt(columns, 4)
        );
    }

    private String columnAt(List<String> columns, int index) {
        return index < columns.size() ? columns.get(index) : "";
    }

    private String stripBom(String line) {
        return line.startsWith(UTF8_BOM) ? line.substring(1) : line;
    }

    private static InputStream openFileUnchecked(Path path) {
        try {
            return Files.newInputStream(path);
        } catch (IOException ex) {
            throw new UncheckedIOExceptionWrapper(ex);
        }
    }

    private static final class UncheckedIOExceptionWrapper extends RuntimeException {
        private final IOException cause;

        private UncheckedIOExceptionWrapper(IOException cause) {
            super(cause);
            this.cause = cause;
        }
    }
}

package iptv_filter;

import iptv_filter.controller.IptvFilterController;
import iptv_filter.dto.FilterConfigDto;
import iptv_filter.dto.IptvUrlConfigDto;
import iptv_filter.model.ChannelFilterService;
import iptv_filter.model.ChannelRequestRepository;
import iptv_filter.model.config.YamlIptvConfigLoader;
import iptv_filter.model.fetcher.PlaylistFetcherFactory;
import iptv_filter.model.fetcher.ReferencePlaylistSourceResolver;
import iptv_filter.model.parser.M3uPlaylistParser;
import iptv_filter.model.repository.CsvChannelRequestRepository;
import iptv_filter.model.service.IptvFilterService;
import iptv_filter.model.strategy.CompositeChannelMatchingStrategy;
import iptv_filter.model.writer.Utf8CsvAvailableChannelsWriter;
import iptv_filter.model.writer.Utf8M3uPlaylistWriter;
import iptv_filter.view.ConsoleFilterView;
import iptv_filter.view.FilterView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Application entry point (Composition Root) that wires MVC components and runs the IPTV filter.
 */
public final class Main {

    public static final String DEFAULT_CSV_RESOURCE = "canales_iptv_colombia_latam_deportes-v2.csv";

    public static void main(String[] args) {
        IptvUrlConfigDto yamlConfig = new YamlIptvConfigLoader().loadDefault();
        FilterConfigDto config = parseArgs(args, yamlConfig);
        IptvFilterController controller = createController(config, yamlConfig);
        int exitCode = controller.execute(config);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static FilterConfigDto parseArgs(String[] args) {
        return parseArgs(args, new YamlIptvConfigLoader().loadDefault());
    }

    static FilterConfigDto parseArgs(String[] args, IptvUrlConfigDto yamlConfig) {
        String csvSource = yamlConfig.csvResource();
        boolean fromClasspath = true;
        Path outputDir = resolveOutputDirectory(yamlConfig);
        Path outputPath = outputDir.resolve(yamlConfig.outputFilename());
        Path availableCsvPath = outputDir.resolve(yamlConfig.availableChannelsFilename());
        Optional<String> localOverride = Optional.empty();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (("--csv".equals(arg) || "-c".equals(arg)) && i + 1 < args.length) {
                csvSource = args[++i];
                fromClasspath = false;
            } else if (arg.startsWith("--csv=")) {
                csvSource = arg.substring("--csv=".length());
                fromClasspath = false;
            } else if (("--output".equals(arg) || "-o".equals(arg)) && i + 1 < args.length) {
                outputPath = Path.of(args[++i]);
                availableCsvPath = siblingCsvPath(outputPath, yamlConfig.availableChannelsFilename());
            } else if (arg.startsWith("--output=")) {
                outputPath = Path.of(arg.substring("--output=".length()));
                availableCsvPath = siblingCsvPath(outputPath, yamlConfig.availableChannelsFilename());
            } else if (("--source".equals(arg) || "-s".equals(arg)) && i + 1 < args.length) {
                localOverride = Optional.of(args[++i]);
            } else if (arg.startsWith("--source=")) {
                localOverride = Optional.of(arg.substring("--source=".length()));
            }
        }
        return new FilterConfigDto(csvSource, fromClasspath, outputPath, availableCsvPath, localOverride);
    }

    static IptvFilterController createController(FilterConfigDto config, IptvUrlConfigDto yamlConfig) {
        ChannelRequestRepository repository = config.fromClasspath()
                ? CsvChannelRequestRepository.fromClasspath(config.csvSource())
                : CsvChannelRequestRepository.fromFile(Path.of(config.csvSource()));

        ChannelFilterService service = new IptvFilterService(
                repository,
                PlaylistFetcherFactory.createDefault(),
                new ReferencePlaylistSourceResolver(yamlConfig, config.localM3uOverride()),
                new M3uPlaylistParser(),
                CompositeChannelMatchingStrategy.defaultStrategy(),
                new Utf8M3uPlaylistWriter(),
                new Utf8CsvAvailableChannelsWriter()
        );
        FilterView view = new ConsoleFilterView();
        return new IptvFilterController(service, view);
    }

    private static Path resolveOutputDirectory(IptvUrlConfigDto yamlConfig) {
        Path configuredDir = Path.of(yamlConfig.outputDirectory());
        if (!configuredDir.isAbsolute()
                && yamlConfig.outputDirectory().replace('\\', '/').startsWith("src/")
                && !Files.isDirectory(Path.of("src", "main", "resources"))
                && Files.isDirectory(Path.of("app", "src", "main", "resources"))) {
            configuredDir = Path.of("app").resolve(configuredDir);
        }
        return configuredDir;
    }

    private static Path siblingCsvPath(Path outputPath, String filename) {
        Path parent = outputPath.getParent();
        return parent != null ? parent.resolve(filename) : Path.of(filename);
    }
}

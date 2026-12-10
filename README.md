# IPTV Filter

IPTV Filter is a Java 21 console application that reads requested channels from a CSV file, searches one or more M3U/M3U8 playlists, and generates:

- A filtered M3U playlist containing the channels that were found.
- A UTF-8 CSV list of the channel names available in the loaded playlists.
- Console reports showing matches, missing channels, warnings, and output paths.

The project uses a Gradle multi-project structure and follows an MVC-style design with interfaces for fetching, parsing, matching, repositories, and output writers.

## Project structure

```text
iptv_filter/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/iptv_filter/
│       │   └── resources/application.yml
│       └── test/java/iptv_filter/
├── build.gradle
├── settings.gradle
└── gradlew
```

## Important classes

| Class | Responsibility |
|---|---|
| `iptv_filter.Main` | Composition root and application entry point. Loads YAML configuration, parses command-line arguments, and connects the application components. |
| `IptvFilterController` | MVC controller that starts filtering and sends progress and final reports to the view. |
| `IptvFilterService` | Facade that coordinates CSV loading, source resolution, playlist fetching/parsing, channel matching, and file export. |
| `CsvChannelRequestRepository` | Reads requested channels from a classpath resource or a local CSV file. |
| `ReferencePlaylistSourceResolver` | Chooses the prioritized playlist sources from the channel region, category, CSV source, and `application.yml`. |
| `PlaylistFetcherFactory` | Creates a cached fetcher that supports HTTP/HTTPS URLs and local files. |
| `M3uPlaylistParser` | Converts M3U/M3U8 text into `M3uEntryDto` objects. |
| `CompositeChannelMatchingStrategy` | Applies exact matching first and normalized matching second. |
| `Utf8M3uPlaylistWriter` | Writes the filtered `.m3u` playlist. |
| `Utf8CsvAvailableChannelsWriter` | Writes the available channel names to a UTF-8 CSV file. |
| `ConsoleFilterView` | Console implementation that displays progress and the execution report. |

DTO records such as `ChannelRequestDto`, `M3uEntryDto`, `FilterConfigDto`, and `FilterReportDto` carry data between the layers.

## Processing flow

1. `Main` loads `application.yml`.
2. `CsvChannelRequestRepository` reads the requested channel names.
3. `ReferencePlaylistSourceResolver` determines the playlist sources for each channel.
4. `PlaylistFetcherFactory` downloads or reads each playlist through a cache.
5. `M3uPlaylistParser` extracts channel metadata and stream URLs.
6. `CompositeChannelMatchingStrategy` searches for exact or normalized name matches.
7. The writers generate the filtered M3U and available-channel CSV files.

## Requirements

- Java 21
- Internet access when using HTTP/HTTPS playlist sources

## Run

On Linux or macOS:

```bash
./gradlew :app:run
```

On Windows:

```powershell
gradlew.bat :app:run
```

Useful command-line arguments:

```bash
./gradlew :app:run --args="--csv /path/to/channels.csv"
./gradlew :app:run --args="--output /path/to/filtered.m3u"
./gradlew :app:run --args="--source /path/to/master.m3u"
```

Options can be combined. `-c`, `-o`, and `-s` are short forms of `--csv`, `--output`, and `--source`.

Run the test suite:

```bash
./gradlew test
```

## Configuration

The default configuration is in `app/src/main/resources/application.yml`. It defines:

- The default input CSV resource.
- The M3U and available-channel CSV output paths.
- Regional, language, and category playlist URLs.

The default input CSV uses these columns:

```text
Canal,Pais_Region,Categoria,Fuente_Lista_M3U,Notas
```